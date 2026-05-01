// ════════════════════════════════════════════════════════
// OAuth2Config.java — Spring Security OAuth2
// ════════════════════════════════════════════════════════
package com.nexacity.server.config;

import com.nexacity.server.security.JwtService;
import com.nexacity.server.service.OAuth2UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.*;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

@Configuration
@RequiredArgsConstructor
public class OAuth2Config {

    private final JwtService     jwtService;
    private final OAuth2UserService oAuth2UserService;

    // ── Регистрации OAuth2 провайдеров ───────────────────
    @Bean
    public ClientRegistrationRepository clientRegistrations(
            org.springframework.core.env.Environment env) {

        // Google — полная поддержка через spring-security-oauth2-client
        ClientRegistration google = ClientRegistration
            .withRegistrationId("google")
            .clientId(env.getProperty("spring.security.oauth2.client.registration.google.client-id", "YOUR_GOOGLE_CLIENT_ID"))
            .clientSecret(env.getProperty("spring.security.oauth2.client.registration.google.client-secret", "YOUR_GOOGLE_SECRET"))
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri("{baseUrl}/login/oauth2/code/google")
            .scope("openid", "profile", "email")
            .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
            .tokenUri("https://www.googleapis.com/oauth2/v4/token")
            .userInfoUri("https://www.googleapis.com/oauth2/v3/userinfo")
            .userNameAttributeName("sub")
            .clientName("Google")
            .build();

        // Яндекс ID — кастомный провайдер
        ClientRegistration yandex = ClientRegistration
            .withRegistrationId("yandex")
            .clientId(env.getProperty("yandex.oauth.client-id", "YOUR_YANDEX_CLIENT_ID"))
            .clientSecret(env.getProperty("yandex.oauth.client-secret", "YOUR_YANDEX_SECRET"))
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri("{baseUrl}/login/oauth2/code/yandex")
            .scope("login:email", "login:info", "login:avatar")
            .authorizationUri("https://oauth.yandex.ru/authorize")
            .tokenUri("https://oauth.yandex.ru/token")
            .userInfoUri("https://login.yandex.ru/info")
            .userNameAttributeName("id")
            .clientName("Яндекс")
            .build();

        return new InMemoryClientRegistrationRepository(google, yandex);
    }
}

// ════════════════════════════════════════════════════════
// OAuth2UserService.java — обработчик успешного OAuth2 входа
// ════════════════════════════════════════════════════════
package com.nexacity.server.service;

import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.*;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuth2UserService implements org.springframework.security.oauth2.client.userinfo.OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserRepository userRepo;
    private final JwtService     jwtService;
    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest req) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = delegate.loadUser(req);
        String provider      = req.getClientRegistration().getRegistrationId();

        try {
            return processUser(provider, oAuth2User);
        } catch (Exception e) {
            log.error("OAuth2 processing error: {}", e.getMessage());
            throw new OAuth2AuthenticationException("OAuth processing failed");
        }
    }

    private OAuth2User processUser(String provider, OAuth2User oAuth2User) {
        Map<String, Object> attrs = oAuth2User.getAttributes();

        String email, name, avatarUrl, providerId;

        if ("google".equals(provider)) {
            email      = (String) attrs.get("email");
            name       = (String) attrs.get("name");
            avatarUrl  = (String) attrs.get("picture");
            providerId = (String) attrs.get("sub");
        } else if ("yandex".equals(provider)) {
            email      = (String) attrs.get("default_email");
            name       = (String) attrs.getOrDefault("real_name",
                             attrs.get("display_name"));
            // Яндекс: URL аватара собирается из поля login
            String login = (String) attrs.get("login");
            avatarUrl    = login != null
                ? "https://avatars.yandex.net/get-yapic/" + attrs.get("default_avatar_id") + "/islands-200"
                : null;
            providerId   = String.valueOf(attrs.get("id"));
        } else {
            throw new OAuth2AuthenticationException("Unknown provider: " + provider);
        }

        if (email == null) throw new OAuth2AuthenticationException("Email not provided");

        // Найти или создать пользователя
        User user = userRepo.findByEmail(email).orElse(null);
        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setRole(User.Role.USER);
            user.setNexaCoins(0); user.setLevel(1); user.setXpPoints(0);
        }

        // Обновить данные из провайдера
        if (name != null)      user.setName(name);
        if (avatarUrl != null) user.setAvatarUrl(avatarUrl);
        user.setVerified(true);  // OAuth2 — email уже подтверждён
        user = userRepo.save(user);

        log.info("OAuth2 login: provider={} email={} userId={}", provider, email, user.getId());
        return oAuth2User;
    }
}

// ════════════════════════════════════════════════════════
// OAuth2SuccessHandler.java — после OAuth редиректим с JWT
// ════════════════════════════════════════════════════════
package com.nexacity.server.security;

import com.nexacity.server.repository.UserRepository;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepo;
    private final JwtService     jwtService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest req,
                                          HttpServletResponse res,
                                          Authentication auth) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) auth.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        if (email == null) email = oAuth2User.getAttribute("default_email");

        var userOpt = userRepo.findByEmail(email);
        if (userOpt.isEmpty()) { res.sendRedirect("/login?error"); return; }

        var user         = userOpt.get();
        String access    = jwtService.generateAccess(user);
        String refresh   = jwtService.generateRefresh(user);

        // Для веб: редирект с токенами в URL (или можно в cookie)
        // Для мобильного: deep link nexacity://app/oauth?token=...
        String redirectUrl = "nexacity://app/oauth/callback"
            + "?access="  + access
            + "&refresh=" + refresh;
        res.sendRedirect(redirectUrl);
    }
}
