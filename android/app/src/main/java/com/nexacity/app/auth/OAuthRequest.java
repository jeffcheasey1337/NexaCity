// ════════════════════════════════════════════════════════
// OAuthRequest.java — общая модель OAuth запроса на сервер
// ════════════════════════════════════════════════════════
package com.nexacity.app.auth;

public class OAuthRequest {
    public String token;        // access_token от провайдера
    public String provider;     // "GOOGLE" | "YANDEX" | "VK"
    public String providerId;   // UID в системе провайдера
    public String name;
    public String email;
    public String avatarUrl;
}

// ════════════════════════════════════════════════════════
// LoginActivityPatch.java — добавить в LoginActivity
// Показывает как подключить все три кнопки OAuth
// ════════════════════════════════════════════════════════