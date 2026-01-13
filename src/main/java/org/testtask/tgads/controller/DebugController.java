package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.testtask.tgads.service.UserService;

@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class DebugController {

    private final UserService userService;

    @PostMapping("/make-me-admin")
    public ResponseEntity<?> makeMeAdmin(@RequestHeader("X-Telegram-Id") Long telegramId) {
        return ResponseEntity.ok(userService.setAdmin(telegramId, true));
    }
}
