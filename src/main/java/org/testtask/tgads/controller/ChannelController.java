package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.testtask.tgads.entity.Channel;
import org.testtask.tgads.service.ChannelService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChannelController {

    private final ChannelService channelService;

    @PostMapping("/add")
    public ResponseEntity<?> addChannel(@RequestHeader("X-Telegram-Id") Long telegramId,
                                        @RequestBody Map<String, String> payload) {
        try {
            String username = payload.get("username");
            Channel channel = channelService.addChannel(telegramId, username);
            return ResponseEntity.ok(channel);
        } catch (Exception e) {
            e.printStackTrace(); // Print full stack trace
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Channel>> getMyChannels(@RequestHeader("X-Telegram-Id") Long telegramId) {
        return ResponseEntity.ok(channelService.getUserChannels(telegramId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteChannel(@RequestHeader("X-Telegram-Id") Long telegramId,
                                           @PathVariable Long id) {
        channelService.deleteChannel(id);
        return ResponseEntity.ok().build();
    }
}
