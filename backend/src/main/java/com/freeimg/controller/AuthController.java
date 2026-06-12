package com.freeimg.controller;

import com.freeimg.common.Result;
import com.freeimg.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final WebClient.Builder webClientBuilder;

    @Value("${freeimg.turnstile.secret-key:}")
    private String turnstileSecretKey;

    @Value("${freeimg.turnstile.site-key:}")
    private String turnstileSiteKey;

    @Data
    static class RegisterRequest {
        private String username;
        private String password;
        private String inviteCode;
        private String turnstileToken;
    }

    @Data
    static class LoginRequest {
        private String username;
        private String password;
        private String turnstileToken;
    }

    private boolean verifyTurnstile(String token) {
        if (turnstileSecretKey == null || turnstileSecretKey.isBlank()) {
            return true;
        }
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            Map<String, Object> result = webClientBuilder.build()
                    .post()
                    .uri("https://challenges.cloudflare.com/turnstile/v0/siteverify")
                    .bodyValue(Map.of("secret", turnstileSecretKey, "response", token))
                    .retrieve()
                    .bodyToMono(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            return result != null && Boolean.TRUE.equals(result.get("success"));
        } catch (Exception e) {
            return false;
        }
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest req) {
        if (!verifyTurnstile(req.getTurnstileToken())) {
            return Result.fail("人机验证失败");
        }
        userService.register(req.getUsername(), req.getPassword(), req.getInviteCode());
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<Object> login(@RequestBody LoginRequest req,
                                jakarta.servlet.http.HttpServletRequest request) {
        if (!verifyTurnstile(req.getTurnstileToken())) {
            return Result.fail("人机验证失败");
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        String token = userService.loginWithIp(req.getUsername(), req.getPassword(), ip);
        return Result.ok(java.util.Map.of("token", token));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        cn.dev33.satoken.stp.StpUtil.logout();
        return Result.ok();
    }

    @GetMapping("/me")
    public Result<Object> me() {
        return Result.ok(userService.getCurrentUser());
    }

    @GetMapping("/turnstile-site-key")
    public Result<Object> getTurnstileSiteKey() {
        return Result.ok(java.util.Map.of("siteKey", turnstileSiteKey != null ? turnstileSiteKey : ""));
    }
}
