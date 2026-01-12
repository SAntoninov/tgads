package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.testtask.tgads.entity.Ticket;
import org.testtask.tgads.service.TicketService;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;

    /**
     * Create new support ticket
     */
    @PostMapping
    public ResponseEntity<Ticket> createTicket(@RequestHeader("X-Telegram-Id") Long telegramId,
                                                @RequestBody Map<String, String> request) {
        try {
            String subject = request.get("subject");
            String message = request.get("message");

            if (subject == null || message == null) {
                return ResponseEntity.badRequest().build();
            }

            Ticket ticket = ticketService.createTicket(telegramId, subject, message);
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            log.error("Failed to create ticket", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get my tickets
     */
    @GetMapping("/my")
    public ResponseEntity<List<Ticket>> getMyTickets(@RequestHeader("X-Telegram-Id") Long telegramId) {
        List<Ticket> tickets = ticketService.getTicketsByTelegramId(telegramId);
        return ResponseEntity.ok(tickets);
    }

    /**
     * Get ticket by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable Long id) {
        try {
            Ticket ticket = ticketService.getTicketById(id);
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
