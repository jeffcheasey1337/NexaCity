package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/restaurants") @RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantRepository repo;
    private final MenuItemRepository menuRepo;
    @GetMapping public ResponseEntity<ApiResponse<List<Restaurant>>> list(
            @RequestParam(required=false) String cuisine) {
        List<Restaurant> items = cuisine != null ?
            repo.findByCuisineTypeAndIsActiveTrue(cuisine) : repo.findByIsActiveTrue();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
    @GetMapping("/{id}") public ResponseEntity<ApiResponse<Restaurant>> get(@PathVariable Long id) {
        return repo.findById(id).map(r -> ResponseEntity.ok(ApiResponse.ok(r)))
            .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/{id}/menu") public ResponseEntity<ApiResponse<List<MenuItem>>> menu(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(menuRepo.findByRestaurantIdAndIsAvailableTrue(id)));
    }
    @PostMapping public ResponseEntity<ApiResponse<Restaurant>> create(@RequestBody Restaurant r) {
        return ResponseEntity.ok(ApiResponse.ok(repo.save(r)));
    }
}