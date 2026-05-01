// ════════════════════════════════════════════════════════
// ProductService.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.service;

import com.nexacity.server.dto.response.*;
import com.nexacity.server.dto.request.*;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repo;
    private final UserRepository    userRepo;

    public ApiResponse<PagedResult<ProductDto>> getProducts(
            Long catId, String search, Double minP, Double maxP,
            String sort, Pageable pageable) {
        Page<Product> page;
        if (catId != null)
            page = repo.findByCategoryIdAndIsActiveTrue(catId, pageable);
        else if (search != null && !search.isEmpty())
            page = repo.findByTitleContainingIgnoreCaseAndIsActiveTrue(search, pageable);
        else if (minP != null && maxP != null)
            page = repo.findByPriceRange(minP, maxP, pageable);
        else
            page = repo.findByIsActiveTrueOrderByRatingDesc(pageable);

        PagedResult<ProductDto> result = new PagedResult<>();
        result.items      = page.getContent().stream().map(ProductDto::from).collect(Collectors.toList());
        result.total      = (int) page.getTotalElements();
        result.page       = page.getNumber() + 1;
        result.totalPages = page.getTotalPages();
        result.hasNext    = page.hasNext();
        return ApiResponse.ok(result);
    }

    public ApiResponse<List<ProductDto>> getFeatured() {
        return ApiResponse.ok(
            repo.findTop10ByIsFeaturedTrueAndIsActiveTrueOrderByRatingDesc()
                .stream().map(ProductDto::from).collect(Collectors.toList()));
    }

    public ApiResponse<ProductDto> getById(long id) {
        Product p = repo.findById(id).orElseThrow(() -> new RuntimeException("Товар не найден"));
        return ApiResponse.ok(ProductDto.from(p));
    }

    @Transactional
    public ApiResponse<ProductDto> create(ProductRequest req) {
        Product p = Product.builder()
            .title(req.getTitle()).description(req.getDescription())
            .price(req.getPrice()).oldPrice(req.getOldPrice())
            .stockCount(req.getStockCount()).imageUrls(req.getImageUrls())
            .tags(req.getTags()).build();
        return ApiResponse.ok(ProductDto.from(repo.save(p)));
    }

    @Transactional
    public ApiResponse<ProductDto> update(long id, ProductRequest req) {
        Product p = repo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        p.setTitle(req.getTitle()); p.setDescription(req.getDescription());
        p.setPrice(req.getPrice()); p.setOldPrice(req.getOldPrice());
        p.setStockCount(req.getStockCount());
        return ApiResponse.ok(ProductDto.from(repo.save(p)));
    }

    @Transactional
    public void delete(long id) {
        Product p = repo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        p.setActive(false);
        repo.save(p); // soft delete
    }
}

// ════════════════════════════════════════════════════════
// OrderService.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.service;

import com.nexacity.server.dto.request.*;
import com.nexacity.server.dto.response.*;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class OrderService {

    private final OrderRepository   orderRepo;
    private final UserRepository    userRepo;
    private final ProductRepository productRepo;

    @Transactional
    public ApiResponse<OrderDto> create(CreateOrderRequest req, long userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = Order.builder()
            .user(user)
            .orderNumber("NC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
            .type(Order.OrderType.valueOf(req.getType()))
            .status(Order.OrderStatus.PENDING)
            .paymentMethod(Order.PaymentMethod.valueOf(req.getPaymentMethod()))
            .promoCode(req.getPromoCode())
            .build();

        // Build items
        double total = 0;
        List<OrderItem> items = new java.util.ArrayList<>();
        for (OrderItemRequest ir : req.getItems()) {
            Product p = productRepo.findById(ir.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found: " + ir.getProductId()));
            int updated = productRepo.decrementStock(ir.getProductId(), ir.getQuantity());
            if (updated == 0) throw new RuntimeException("Товар '" + p.getTitle() + "' нет в наличии");
            OrderItem item = new OrderItem();
            item.setOrder(order); item.setProduct(p);
            item.setProductTitle(p.getTitle());
            item.setUnitPrice(p.getPrice()); item.setQuantity(ir.getQuantity());
            item.setItemTotal(p.getPrice() * ir.getQuantity());
            total += item.getItemTotal();
            items.add(item);
        }
        order.setItems(items);
        order.setItemsTotal(total);
        order.setDeliveryFee(req.getDeliveryFee() != null ? req.getDeliveryFee() : 0);
        order.setTotalAmount(total + order.getDeliveryFee() - order.getDiscount());

        return ApiResponse.ok(OrderDto.from(orderRepo.save(order)));
    }

    public ApiResponse<OrderDto> getById(long id, long userId) {
        Order o = orderRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Заказ не найден"));
        if (o.getUser().getId() != userId)
            throw new RuntimeException("Нет доступа к заказу");
        return ApiResponse.ok(OrderDto.from(o));
    }

    public ApiResponse<List<OrderDto>> getOrders(long userId, String status, String type) {
        List<Order> orders;
        if ("ACTIVE".equals(status)) {
            orders = orderRepo.findByUserIdAndStatusNotIn(userId,
                List.of(Order.OrderStatus.DONE, Order.OrderStatus.CANCELLED));
        } else {
            orders = orderRepo.findByUserIdOrderByCreatedAtDesc(userId);
        }
        return ApiResponse.ok(orders.stream().map(OrderDto::from).collect(Collectors.toList()));
    }

    @Transactional
    public ApiResponse<OrderDto> updateStatus(long id, String status, long userId) {
        Order o = orderRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Not found"));
        o.setStatus(Order.OrderStatus.valueOf(status));
        return ApiResponse.ok(OrderDto.from(orderRepo.save(o)));
    }

    @Transactional
    public ApiResponse<OrderDto> cancel(long id, long userId) {
        return updateStatus(id, "CANCELLED", userId);
    }

    @Transactional
    public ApiResponse<PaymentResultDto> pay(long id, PaymentRequest req, long userId) {
        Order o = orderRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Not found"));
        o.setPaid(true);
        o.setStatus(Order.OrderStatus.CONFIRMED);
        orderRepo.save(o);
        // Add NexaCoins (1% of order)
        int coins = (int)(o.getTotalAmount() * 0.01);
        userRepo.addCoins(userId, coins);
        return ApiResponse.ok(new PaymentResultDto(true, UUID.randomUUID().toString(), o.getTotalAmount()));
    }
}

// ════════════════════════════════════════════════════════
// AdminService.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.service;

import com.nexacity.server.dto.response.*;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class AdminService {

    private final UserRepository    userRepo;
    private final OrderRepository   orderRepo;
    private final ProductRepository productRepo;

    public ApiResponse<AdminStatsDto> getStats() {
        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);
        LocalDateTime dayAgo   = LocalDateTime.now().minusDays(1);

        AdminStatsDto s = new AdminStatsDto();
        s.totalUsers     = userRepo.count();
        s.totalOrders    = orderRepo.count();
        s.totalProducts  = productRepo.count();
        s.totalRevenue   = orDefault(orderRepo.sumRevenueSince(monthAgo));
        s.revenueToday   = orDefault(orderRepo.sumRevenueSince(dayAgo));
        s.newUsersToday  = (int) userRepo.countNewUsers(dayAgo);
        s.ordersToday    = (int) orderRepo.countByStatus(Order.OrderStatus.DONE);
        s.pendingDisputes = (int) orderRepo.countByStatus(Order.OrderStatus.PENDING);
        return ApiResponse.ok(s);
    }

    public ApiResponse<List<OrderDto>> getDisputes() {
        return ApiResponse.ok(
            orderRepo.findByStatusIn(List.of(Order.OrderStatus.PENDING))
                .stream().map(OrderDto::from).collect(Collectors.toList()));
    }

    public ApiResponse<PagedResult<UserDto>> getUsers(String role, int page, int limit) {
        List<User> users = role != null
            ? userRepo.findByRole(User.Role.valueOf(role))
            : userRepo.findAll(PageRequest.of(page - 1, limit)).getContent();
        PagedResult<UserDto> r = new PagedResult<>();
        r.items = users.stream().map(UserDto::from).collect(Collectors.toList());
        r.total = (int) userRepo.count(); r.page = page;
        return ApiResponse.ok(r);
    }

    @Transactional public void banUser(long id)       { userRepo.setBanned(id, true); }
    @Transactional public void approveProduct(long id) {
        productRepo.findById(id).ifPresent(p -> { p.setActive(true); productRepo.save(p); });
    }
    @Transactional public void verifySeller(long id)  { userRepo.setBanned(id, false); }

    private double orDefault(Double v) { return v != null ? v : 0.0; }
}

// ════════════════════════════════════════════════════════
// ApiResponse.java + DTOs (shared)
// ════════════════════════════════════════════════════════
package com.nexacity.server.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class ApiResponse<T> {
    public boolean success;
    public String  message;
    public T       data;

    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> r = new ApiResponse<>(); r.success = true; r.data = data; return r;
    }
    public static <T> ApiResponse<T> error(String msg) {
        ApiResponse<T> r = new ApiResponse<>(); r.success = false; r.message = msg; return r;
    }
}

@Data
public class PagedResult<T> {
    public List<T> items;
    public int     total, page, totalPages;
    public boolean hasNext;
}

@Data
public class AuthResult {
    public String  accessToken, refreshToken;
    public UserDto user;
    public AuthResult(String a, String r, UserDto u) { accessToken=a; refreshToken=r; user=u; }
}

@Data
public class UserDto {
    public long    id; public String name, email, phone, avatarUrl, role;
    public boolean isVerified; public int nexaCoins, level, xpPoints; public float rating;
    public static UserDto from(com.nexacity.server.entity.User u) {
        UserDto d = new UserDto();
        d.id=u.getId(); d.name=u.getName(); d.email=u.getEmail();
        d.phone=u.getPhone(); d.avatarUrl=u.getAvatarUrl();
        d.role=u.getRole().name(); d.isVerified=u.isVerified();
        d.nexaCoins=u.getNexaCoins(); d.level=u.getLevel();
        d.xpPoints=u.getXpPoints(); d.rating=u.getRating();
        return d;
    }
}

@Data
public class ProductDto {
    public long    id, sellerId, categoryId; public String title, description;
    public double  price, oldPrice; public int stockCount, reviewCount; public float rating;
    public java.util.List<String> imageUrls, tags;
    public boolean isActive, isFeatured; public UserDto seller;
    public static ProductDto from(com.nexacity.server.entity.Product p) {
        ProductDto d = new ProductDto();
        d.id=p.getId(); d.title=p.getTitle(); d.description=p.getDescription();
        d.price=p.getPrice(); d.oldPrice=p.getOldPrice(); d.stockCount=p.getStockCount();
        d.reviewCount=p.getReviewCount(); d.rating=p.getRating();
        d.imageUrls=p.getImageUrls(); d.tags=p.getTags();
        d.isActive=p.isActive(); d.isFeatured=p.isFeatured();
        if (p.getSeller() != null) d.seller = UserDto.from(p.getSeller());
        return d;
    }
}

@Data
public class OrderDto {
    public long    id, userId; public String orderNumber, type, status, paymentMethod;
    public double  itemsTotal, deliveryFee, discount, totalAmount; public boolean isPaid;
    public static OrderDto from(com.nexacity.server.entity.Order o) {
        OrderDto d = new OrderDto();
        d.id=o.getId(); d.userId=o.getUser().getId();
        d.orderNumber=o.getOrderNumber(); d.type=o.getType().name();
        d.status=o.getStatus().name(); d.isPaid=o.isPaid();
        d.itemsTotal=o.getItemsTotal(); d.deliveryFee=o.getDeliveryFee();
        d.discount=o.getDiscount(); d.totalAmount=o.getTotalAmount();
        if (o.getPaymentMethod() != null) d.paymentMethod=o.getPaymentMethod().name();
        return d;
    }
}

@Data
public class AdminStatsDto {
    public long   totalUsers, totalOrders, totalProducts;
    public double totalRevenue, revenueToday;
    public int    newUsersToday, ordersToday, pendingDisputes;
}

@Data
public class PaymentResultDto {
    public boolean success; public String transactionId; public double amount;
    public PaymentResultDto(boolean s, String t, double a) { success=s; transactionId=t; amount=a; }
}
