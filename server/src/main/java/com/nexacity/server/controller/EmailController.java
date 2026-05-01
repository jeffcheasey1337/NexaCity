package com.nexacity.server.controller;

import com.nexacity.server.dto.request.ForgotPasswordRequest;
import com.nexacity.server.dto.request.ResetPasswordRequest;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.service.email.EmailConfirmationService;
import com.nexacity.server.service.email.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class EmailController {

    private final PasswordResetService     passwordResetService;
    private final EmailConfirmationService confirmationService;

    /** POST /api/v1/auth/forgot-password */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest req) {
        passwordResetService.requestReset(req.getEmail());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    /** POST /api/v1/auth/reset-password */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest req) {
        passwordResetService.resetPassword(req.getToken(), req.getNewPassword());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    /** GET /api/v1/auth/confirm?token=... */
    @GetMapping("/confirm")
    public ResponseEntity<ApiResponse<Void>> confirm(@RequestParam String token) {
        confirmationService.confirm(token);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
