package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.Post;
import com.nexacity.server.repository.PostRepository;
import com.nexacity.server.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/posts") @RequiredArgsConstructor
public class PostController {
    private final PostRepository repo;
    private final JwtService jwtService;
    @GetMapping public ResponseEntity<ApiResponse<List<Post>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(repo.findAllByOrderByCreatedAtDesc()));
    }
    @PostMapping public ResponseEntity<ApiResponse<Post>> create(
            @RequestBody Post post, HttpServletRequest req) {
        String token = req.getHeader("Authorization").substring(7);
        post.setUserId(Long.parseLong(jwtService.extractUserId(token)));
        return ResponseEntity.ok(ApiResponse.ok(repo.save(post)));
    }
    @PostMapping("/{id}/like") public ResponseEntity<ApiResponse<Void>> like(@PathVariable Long id) {
        repo.findById(id).ifPresent(p -> { p.setLikesCount(p.getLikesCount()+1); repo.save(p); });
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}