package com.activitymonitor.domain.port.in;

import com.activitymonitor.domain.model.AdminUser;

/**
 * Yönetici kimlik doğrulama use case portu.
 */
public interface AdminAuthUseCase {

    record LoginCommand(String username, String password) {}

    record TokenPair(String accessToken, String refreshToken, long expiresIn) {}

    /**
     * Kullanıcı adı ve şifre ile giriş yapar, JWT token çifti döner.
     */
    TokenPair login(LoginCommand command);

    /**
     * Refresh token ile yeni access token üretir.
     */
    TokenPair refresh(String refreshToken);

    /**
     * Token'dan yönetici kullanıcıyı yükler.
     */
    AdminUser loadByUsername(String username);
}
