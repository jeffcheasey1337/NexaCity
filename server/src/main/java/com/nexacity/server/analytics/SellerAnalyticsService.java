// ════════════════════════════════════════════════════════
// SellerAnalyticsController.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.analytics;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.nexacity.server.dto.response.ApiResponse;

@Tag(name = "Аналитика продавца")
@RestController
@RequestMapping("/api/v1/seller/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
public class SellerAnalyticsController {

    private final SellerAnalyticsService service;

    @Operation(summary = "Сводная статистика за период")
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<SellerSummary>> getSummary(
            @RequestParam(defaultValue = "7") int days,
            Authentication auth) {
        long sellerId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(service.getSummary(sellerId, days)));
    }

    @Operation(summary = "Выручка по дням/неделям")
    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<java.util.List<RevenuePoint>>> getRevenue(
            @RequestParam(defaultValue = "7")  int days,
            @RequestParam(defaultValue = "DAY") String groupBy,
            Authentication auth) {
        long sellerId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(service.getRevenue(sellerId, days, groupBy)));
    }

    @Operation(summary = "Топ-10 товаров по продажам")
    @GetMapping("/top-products")
    public ResponseEntity<ApiResponse<java.util.List<TopProductStat>>> getTopProducts(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "10") int limit,
            Authentication auth) {
        long sellerId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(service.getTopProducts(sellerId, days, limit)));
    }

    @Operation(summary = "Конверсия корзины → заказ")
    @GetMapping("/conversion")
    public ResponseEntity<ApiResponse<ConversionStats>> getConversion(
            @RequestParam(defaultValue = "30") int days,
            Authentication auth) {
        long sellerId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(service.getConversion(sellerId, days)));
    }

    @Operation(summary = "Заказы по статусам")
    @GetMapping("/orders-by-status")
    public ResponseEntity<ApiResponse<java.util.Map<String, Long>>> getOrdersByStatus(
            Authentication auth) {
        long sellerId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(service.getOrdersByStatus(sellerId)));
    }
}

// ════════════════════════════════════════════════════════
// SellerAnalyticsService.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.analytics;

import com.nexacity.server.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SellerAnalyticsService {

    private final OrderRepository orderRepo;

    public SellerSummary getSummary(long sellerId, int days) {
        LocalDateTime from = LocalDateTime.now().minusDays(days);

        Double revenue     = orderRepo.sumRevenueForSeller(sellerId, from);
        Long   orderCount  = orderRepo.countOrdersForSeller(sellerId, from);
        Double avgOrder    = orderRepo.avgOrderAmountForSeller(sellerId, from);
        Long   newCustomers= orderRepo.countNewCustomersForSeller(sellerId, from);

        // Сравнение с предыдущим периодом
        LocalDateTime prev = from.minusDays(days);
        Double prevRevenue = orderRepo.sumRevenueForSeller(sellerId, prev);
        double revenueGrowth = (revenue != null && prevRevenue != null && prevRevenue > 0)
            ? (revenue - prevRevenue) / prevRevenue * 100 : 0;

        return SellerSummary.builder()
            .revenue(revenue != null ? revenue : 0)
            .orderCount(orderCount != null ? orderCount : 0)
            .avgOrderAmount(avgOrder != null ? avgOrder : 0)
            .newCustomers(newCustomers != null ? newCustomers : 0)
            .revenueGrowthPct(Math.round(revenueGrowth * 10.0) / 10.0)
            .period(days + " дней")
            .build();
    }

    public List<RevenuePoint> getRevenue(long sellerId, int days, String groupBy) {
        LocalDateTime from = LocalDateTime.now().minusDays(days);
        if ("WEEK".equalsIgnoreCase(groupBy)) {
            return orderRepo.revenueByWeekForSeller(sellerId, from);
        }
        return orderRepo.revenueByDayForSeller(sellerId, from);
    }

    public List<TopProductStat> getTopProducts(long sellerId, int days, int limit) {
        LocalDateTime from = LocalDateTime.now().minusDays(days);
        return orderRepo.topProductsForSeller(sellerId, from, limit);
    }

    public ConversionStats getConversion(long sellerId, int days) {
        LocalDateTime from = LocalDateTime.now().minusDays(days);
        Long cartAdds  = orderRepo.countCartAddsForSeller(sellerId, from);
        Long orders    = orderRepo.countOrdersForSeller(sellerId, from);
        double rate    = (cartAdds != null && cartAdds > 0 && orders != null)
            ? (double) orders / cartAdds * 100 : 0;

        return ConversionStats.builder()
            .cartAdds(cartAdds != null ? cartAdds : 0)
            .orders(orders != null ? orders : 0)
            .conversionRatePct(Math.round(rate * 10.0) / 10.0)
            .build();
    }

    public Map<String, Long> getOrdersByStatus(long sellerId) {
        List<Object[]> rows = orderRepo.countOrdersByStatusForSeller(sellerId);
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            result.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return result;
    }
}

// DTOs аналитики
package com.nexacity.server.analytics;

import lombok.*;

@Data @Builder class SellerSummary {
    double revenue, avgOrderAmount, revenueGrowthPct;
    long   orderCount, newCustomers;
    String period;
}

@Data @Builder class RevenuePoint {
    String label;   // "01 янв", "Нед. 1"
    double amount;
    long   orders;
}

@Data @Builder class TopProductStat {
    long   productId;
    String title, imageUrl;
    long   soldCount;
    double revenue;
    float  rating;
}

@Data @Builder class ConversionStats {
    long   cartAdds, orders;
    double conversionRatePct;
}
