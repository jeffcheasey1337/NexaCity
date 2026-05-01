package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.Notification;
import com.nexacity.server.repository.NotificationRepository;
import com.nexacity.server.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/notifications") @RequiredArgsConstructor
public class NotificationController {
    private final NotificationRepository repo;
    private final JwtService jwtService;
    private Long getUserId(HttpServletRequest req) {
        String token = req.getHeader("Authorization").substring(7);
        return Long.parseLong(jwtService.extractUserId(token));
    }
    @GetMapping public ResponseEntity<ApiResponse<List<Notification>>> list(HttpServletRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(repo.findByUserIdOrderByCreatedAtDesc(getUserId(req))));
    }
    @PutMapping("/read-all") public ResponseEntity<ApiResponse<Void>> readAll(HttpServletRequest req) {
        Long uid = getUserId(req);
        repo.findByUserIdOrderByCreatedAtDesc(uid).forEach(n -> { n.setRead(true); repo.save(n); });
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}