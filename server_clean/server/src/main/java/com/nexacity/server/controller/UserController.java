package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/users") @RequiredArgsConstructor
public class UserController {
    private final UserRepository repo;
    private final JwtService jwtService;
    private Long getUserId(HttpServletRequest req) {
        String token = req.getHeader("Authorization").substring(7);
        return Long.parseLong(jwtService.extractUserId(token));
    }
    @GetMapping("/me") public ResponseEntity<ApiResponse<User>> me(HttpServletRequest req) {
        return repo.findById(getUserId(req)).map(u -> ResponseEntity.ok(ApiResponse.ok(u)))
            .orElse(ResponseEntity.notFound().build());
    }
    @PutMapping("/me") public ResponseEntity<ApiResponse<User>> update(
            @RequestBody User updates, HttpServletRequest req) {
        return repo.findById(getUserId(req)).map(u -> {
            if (updates.getName() != null) u.setName(updates.getName());
            if (updates.getBio() != null) u.setBio(updates.getBio());
            if (updates.getAvatarUrl() != null) u.setAvatarUrl(updates.getAvatarUrl());
            if (updates.getPhone() != null) u.setPhone(updates.getPhone());
            return ResponseEntity.ok(ApiResponse.ok(repo.save(u)));
        }).orElse(ResponseEntity.notFound().build());
    }
}