package com.nexacity.server.service;

import com.nexacity.server.dto.request.ProductRequest;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// ════════════════════════════════════════════════════════
// ProductServiceTest
// ════════════════════════════════════════════════════════
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService")
class ProductServiceTest {

    @Mock ProductRepository repo;
    @Mock UserRepository    userRepo;

    @InjectMocks ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
            .id(1L).title("Наушники Sony")
            .price(9990.0).oldPrice(12990.0)
            .stockCount(10).rating(4.7f).reviewCount(42)
            .isActive(true).isFeatured(false)
            .imageUrls(List.of("https://img.test/1.jpg"))
            .build();
    }

    @Test
    @DisplayName("getById — возвращает продукт по id")
    void getById_found_returnsDto() {
        when(repo.findById(1L)).thenReturn(Optional.of(testProduct));

        var result = productService.getById(1L);

        assertThat(result.success).isTrue();
        assertThat(result.data.title).isEqualTo("Наушники Sony");
        assertThat(result.data.price).isEqualTo(9990.0);
    }

    @Test
    @DisplayName("getById — несуществующий id бросает исключение")
    void getById_notFound_throws() {
        when(repo.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(999L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("не найден");
    }

    @Test
    @DisplayName("getFeatured — возвращает список избранных")
    void getFeatured_returnsList() {
        var featured = Product.builder().id(2L).title("iPhone 15").isFeatured(true).build();
        when(repo.findTop10ByIsFeaturedTrueAndIsActiveTrueOrderByRatingDesc())
            .thenReturn(List.of(featured));

        var result = productService.getFeatured();

        assertThat(result.success).isTrue();
        assertThat(result.data).hasSize(1);
        assertThat(result.data.get(0).title).isEqualTo("iPhone 15");
    }

    @Test
    @DisplayName("create — сохраняет продукт и возвращает dto")
    void create_savesProduct() {
        var req = new ProductRequest();
        req.setTitle("Новый товар"); req.setPrice(5000.0);
        req.setStockCount(20); req.setImageUrls(List.of());

        when(repo.save(any())).thenReturn(testProduct);

        var result = productService.create(req);

        assertThat(result.success).isTrue();
        verify(repo).save(any(Product.class));
    }

    @Test
    @DisplayName("delete — soft-delete: is_active = false")
    void delete_setsIsActiveFalse() {
        when(repo.findById(1L)).thenReturn(Optional.of(testProduct));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        productService.delete(1L);

        var captor = ArgumentCaptor.forClass(Product.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
    }

    @Test
    @DisplayName("getProducts — фильтрация по категории")
    void getProducts_byCategory_callsCorrectMethod() {
        Page<Product> page = new PageImpl<>(List.of(testProduct));
        when(repo.findByCategoryIdAndIsActiveTrue(eq(5L), any(Pageable.class)))
            .thenReturn(page);

        var result = productService.getProducts(5L, null, null, null, "rating",
            PageRequest.of(0, 20));

        assertThat(result.data.items).hasSize(1);
        verify(repo).findByCategoryIdAndIsActiveTrue(eq(5L), any());
    }

    @Test
    @DisplayName("getProducts — поиск по названию")
    void getProducts_bySearch_callsSearchMethod() {
        Page<Product> page = new PageImpl<>(List.of(testProduct));
        when(repo.findByTitleContainingIgnoreCaseAndIsActiveTrue(eq("наушники"), any()))
            .thenReturn(page);

        productService.getProducts(null, "наушники", null, null, "rating",
            PageRequest.of(0, 20));

        verify(repo).findByTitleContainingIgnoreCaseAndIsActiveTrue(eq("наушники"), any());
    }
}

// ════════════════════════════════════════════════════════
// AdminServiceTest
// ════════════════════════════════════════════════════════
@ExtendWith(MockitoExtension.class)
@DisplayName("AdminService")
class AdminServiceTest {

    @Mock UserRepository    userRepo;
    @Mock OrderRepository   orderRepo;
    @Mock ProductRepository productRepo;

    @InjectMocks AdminService adminService;

    @Test
    @DisplayName("getStats — агрегирует данные из всех репозиториев")
    void getStats_aggregatesFromAllRepos() {
        when(userRepo.count()).thenReturn(1500L);
        when(orderRepo.count()).thenReturn(3200L);
        when(productRepo.count()).thenReturn(850L);
        when(orderRepo.sumRevenueSince(any())).thenReturn(2_500_000.0);
        when(userRepo.countNewUsers(any())).thenReturn(42L);
        when(orderRepo.countByStatus(any())).thenReturn(15L);

        var result = adminService.getStats();

        assertThat(result.success).isTrue();
        assertThat(result.data.totalUsers).isEqualTo(1500L);
        assertThat(result.data.totalOrders).isEqualTo(3200L);
        assertThat(result.data.totalRevenue).isEqualTo(2_500_000.0);
    }

    @Test
    @DisplayName("banUser — устанавливает isBanned = true")
    void banUser_callsSetBanned() {
        adminService.banUser(42L);

        verify(userRepo).setBanned(42L, true);
    }

    @Test
    @DisplayName("approveProduct — устанавливает isActive = true")
    void approveProduct_activatesProduct() {
        var product = Product.builder().id(5L).isActive(false).build();
        when(productRepo.findById(5L)).thenReturn(Optional.of(product));
        when(productRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        adminService.approveProduct(5L);

        var captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepo).save(captor.capture());
        assertThat(captor.getValue().isActive()).isTrue();
    }

    @Test
    @DisplayName("getStats — нулевая выручка не вызывает NPE")
    void getStats_nullRevenue_returnsZero() {
        when(userRepo.count()).thenReturn(0L);
        when(orderRepo.count()).thenReturn(0L);
        when(productRepo.count()).thenReturn(0L);
        when(orderRepo.sumRevenueSince(any())).thenReturn(null); // нет продаж
        when(userRepo.countNewUsers(any())).thenReturn(0L);
        when(orderRepo.countByStatus(any())).thenReturn(0L);

        assertThatNoException().isThrownBy(() -> adminService.getStats());
    }
}
