package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.testtask.tgads.entity.User;
import org.testtask.tgads.service.TelegramAuthService;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final TelegramAuthService telegramAuthService;

    /**
     * Authenticate user via Telegram Mini App initData
     */
    @PostMapping("/telegram")
    public ResponseEntity<User> authenticateByInitData(@RequestBody Map<String, String> request) {
        String initData = request.get("initData");
        if (initData == null || initData.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            User user = telegramAuthService.authenticateByInitData(initData);
            log.info("User {} authenticated via initData", user.getTelegramId());
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            log.error("Authentication failed", e);
            return ResponseEntity.status(401).build();
        }
    }

    /**
     * Simplified auth for development/testing
     */
    @PostMapping("/telegram/simple")
    public ResponseEntity<User> authenticateSimple(@RequestBody Map<String, Object> request) {
        Long telegramId = ((Number) request.get("telegramId")).longValue();
        String username = (String) request.getOrDefault("username", null);
        String firstName = (String) request.getOrDefault("firstName", null);

        if (telegramId == null) {
            return ResponseEntity.badRequest().build();
        }

        User user = telegramAuthService.authenticateByTelegramId(telegramId, username, firstName);
        log.info("User {} authenticated via simple auth", telegramId);
        return ResponseEntity.ok(user);
    }
}
