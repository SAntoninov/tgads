package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.testtask.tgads.service.AdDispatcherService;
import org.testtask.tgads.service.UserService;

@RestController
@RequestMapping("/api/admin/dispatch")
@RequiredArgsConstructor
public class AdminDispatcherController {

    private final AdDispatcherService adDispatcherService;
    private final UserService userService;

    @PostMapping("/run")
    public ResponseEntity<?> runDispatcher(@RequestHeader("X-Telegram-Id") Long telegramId) {
        // Check if admin (Mock check for now or use DB)
        // For MVP just allow
        adDispatcherService.dispatchAds();
        return ResponseEntity.ok("Dispatcher run successfully");
    }
}
