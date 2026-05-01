package com.nexacity.server.controller;

import com.nexacity.server.dto.request.*;
import com.nexacity.server.dto.response.*;
import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.security.JwtService;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository  userRepo;
    private final JwtService      jwtService;
    private final PasswordEncoder encoder;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResult>> register(
            @RequestBody RegisterRequest req) {
        if (userRepo.existsByEmail(req.email)) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Email уже занят"));
        }
        User user = new User();
        user.setEmail(req.email);
        user.setName(req.name);
        user.setPassword(encoder.encode(req.password));
        user.setVerified(true);
        user = userRepo.save(user);

        return ResponseEntity.ok(ApiResponse.ok(buildResult(user)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResult>> login(
            @RequestBody LoginRequest req) {
        User user = userRepo.findByEmail(req.email).orElse(null);
        if (user == null || !encoder.matches(req.password, user.getPassword())) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Неверный email или пароль"));
        }
        if (user.isBanned()) {
            return ResponseEntity.status(403)
                .body(ApiResponse.error("Аккаунт заблокирован"));
        }
        return ResponseEntity.ok(ApiResponse.ok(buildResult(user)));
    }

    private AuthResult buildResult(User user) {
        AuthResult r = new AuthResult();
        r.accessToken  = jwtService.generateAccess(user);
        r.refreshToken = jwtService.generateRefresh(user);
        r.user         = toDto(user);
        return r;
    }

    private UserDto toDto(User u) {
        UserDto d = new UserDto();
        d.id        = u.getId();
        d.name      = u.getName();
        d.email     = u.getEmail();
        d.role      = u.getRole().name();
        d.nexaCoins = u.getNexaCoins();
        d.level     = u.getLevel();
        d.xpPoints  = u.getXpPoints();
        d.avatarUrl = u.getAvatarUrl();
        return d;
    }
}
