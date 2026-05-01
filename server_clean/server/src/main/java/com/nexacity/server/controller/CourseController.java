package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.Course;
import com.nexacity.server.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/courses") @RequiredArgsConstructor
public class CourseController {
    private final CourseRepository repo;
    @GetMapping public ResponseEntity<ApiResponse<List<Course>>> list(
            @RequestParam(required=false) String category) {
        List<Course> items = category != null ?
            repo.findByCategoryAndIsPublishedTrue(category) : repo.findByIsPublishedTrue();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
    @GetMapping("/{id}") public ResponseEntity<ApiResponse<Course>> get(@PathVariable Long id) {
        return repo.findById(id).map(c -> ResponseEntity.ok(ApiResponse.ok(c)))
            .orElse(ResponseEntity.notFound().build());
    }
    @PostMapping public ResponseEntity<ApiResponse<Course>> create(@RequestBody Course c) {
        c.setPublished(true);
        return ResponseEntity.ok(ApiResponse.ok(repo.save(c)));
    }
}