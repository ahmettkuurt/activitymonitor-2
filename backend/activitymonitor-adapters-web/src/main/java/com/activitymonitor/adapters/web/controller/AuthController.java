package com.activitymonitor.adapters.web.controller;

import com.activitymonitor.adapters.web.dto.request.LoginRequest;
import com.activitymonitor.adapters.web.dto.response.TokenResponse;
import com.activitymonitor.domain.port.in.AdminAuthUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Admin kimlik doğrulama endpoint'leri.
 * JWT Bearer token kullanır.
 *
 * POST /api/v1/auth/login    - Giriş
 * POST /api/v1/auth/refresh  - Token yenileme (JSON body veya header)
 * POST /api/v1/auth/logout   - Çıkış
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AdminAuthUseCase adminAuthUseCase;

    /**
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        AdminAuthUseCase.TokenPair tokenPair = adminAuthUseCase.login(
                new AdminAuthUseCase.LoginCommand(request.getUsername(), request.getPassword()));

        return ResponseEntity.ok(TokenResponse.of(
                tokenPair.accessToken(),
                tokenPair.refreshToken(),
                tokenPair.expiresIn()
        ));
    }

    /**
     * POST /api/v1/auth/refresh
     * Frontend axios interceptor JSON body { refreshToken: "..." } gönderir.
     * Geriye dönük uyumluluk için X-Refresh-Token header'ı da desteklenir.
     */
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @RequestBody(required = false) Map<String, String> body,
            @RequestHeader(value = "X-Refresh-Token", required = false) String headerToken) {

        String refreshToken = (body != null && body.containsKey("refreshToken"))
                ? body.get("refreshToken")
                : headerToken;

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        AdminAuthUseCase.TokenPair tokenPair = adminAuthUseCase.refresh(refreshToken);

        return ResponseEntity.ok(TokenResponse.of(
                tokenPair.accessToken(),
                tokenPair.refreshToken(),
                tokenPair.expiresIn()
        ));
    }

    /**
     * POST /api/v1/auth/logout
     * Frontend logout butonundan çağrılır. Token blacklist mekanizması eklenebilir.
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        // Stateless JWT'de logout client-side'da token silme ile yapılır.
        // Gelecekte token blacklist için: adminAuthUseCase.invalidate(token)
        return ResponseEntity.ok().build();
    }
}
