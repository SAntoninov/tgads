package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.testtask.tgads.entity.User;
import org.testtask.tgads.service.UserService;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    /**
     * Get current user by telegramId
     */
    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser(@RequestHeader("X-Telegram-Id") Long telegramId) {
        try {
            User user = userService.getUserByTelegramId(telegramId);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            log.error("User not found: {}", telegramId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get user balance
     */
    @GetMapping("/balance")
    public ResponseEntity<Map<String, BigDecimal>> getBalance(@RequestHeader("X-Telegram-Id") Long telegramId) {
        try {
            BigDecimal balance = userService.getBalance(telegramId);
            return ResponseEntity.ok(Map.of("balance", balance));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Add balance (for fiat/crypto top-up)
     */
    @PostMapping("/balance/add")
    public ResponseEntity<User> addBalance(@RequestHeader("X-Telegram-Id") Long telegramId,
                                            @RequestBody Map<String, Object> request) {
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            User user = userService.addBalance(telegramId, amount);
            log.info("Added {} to user {} balance", amount, telegramId);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            log.error("Failed to add balance", e);
            return ResponseEntity.badRequest().build();
        }
    }
}
