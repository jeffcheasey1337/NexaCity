package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.Product;
import com.nexacity.server.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/products") @RequiredArgsConstructor
public class ProductController {
    private final ProductRepository repo;
    @GetMapping public ResponseEntity<ApiResponse<List<Product>>> list(
            @RequestParam(required=false) String category,
            @RequestParam(required=false) String q) {
        List<Product> items;
        if (q != null && !q.isEmpty()) items = repo.findByTitleContainingIgnoreCaseAndIsActiveTrue(q);
        else if (category != null && !category.isEmpty()) items = repo.findByCategoryAndIsActiveTrue(category);
        else items = repo.findByIsActiveTrue();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
    @GetMapping("/{id}") public ResponseEntity<ApiResponse<Product>> get(@PathVariable Long id) {
        return repo.findById(id).map(p -> ResponseEntity.ok(ApiResponse.ok(p)))
            .orElse(ResponseEntity.notFound().build());
    }
    @PostMapping public ResponseEntity<ApiResponse<Product>> create(@RequestBody Product p) {
        p.setActive(true);
        return ResponseEntity.ok(ApiResponse.ok(repo.save(p)));
    }
    @PutMapping("/{id}") public ResponseEntity<ApiResponse<Product>> update(
            @PathVariable Long id, @RequestBody Product p) {
        p.setId(id);
        return ResponseEntity.ok(ApiResponse.ok(repo.save(p)));
    }
    @DeleteMapping("/{id}") public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}