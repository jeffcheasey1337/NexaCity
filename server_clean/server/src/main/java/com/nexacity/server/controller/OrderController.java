package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.Order;
import com.nexacity.server.repository.OrderRepository;
import com.nexacity.server.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/orders") @RequiredArgsConstructor
public class OrderController {
    private final OrderRepository repo;
    private final JwtService jwtService;
    private Long getUserId(HttpServletRequest req) {
        String token = req.getHeader("Authorization").substring(7);
        return Long.parseLong(jwtService.extractUserId(token));
    }
    @GetMapping("/my") public ResponseEntity<ApiResponse<List<Order>>> my(HttpServletRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(repo.findByUserIdOrderByCreatedAtDesc(getUserId(req))));
    }
    @PostMapping public ResponseEntity<ApiResponse<Order>> create(
            @RequestBody Order order, HttpServletRequest req) {
        order.setUserId(getUserId(req));
        order.setStatus("PENDING");
        return ResponseEntity.ok(ApiResponse.ok(repo.save(order)));
    }
    @GetMapping("/{id}") public ResponseEntity<ApiResponse<Order>> get(@PathVariable Long id) {
        return repo.findById(id).map(o -> ResponseEntity.ok(ApiResponse.ok(o)))
            .orElse(ResponseEntity.notFound().build());
    }
    @PutMapping("/{id}/status") public ResponseEntity<ApiResponse<Order>> status(
            @PathVariable Long id, @RequestParam String status) {
        return repo.findById(id).map(o -> {
            o.setStatus(status);
            return ResponseEntity.ok(ApiResponse.ok(repo.save(o)));
        }).orElse(ResponseEntity.notFound().build());
    }
}