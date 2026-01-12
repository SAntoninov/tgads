package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.testtask.tgads.entity.AdsSet;
import org.testtask.tgads.entity.Ticket;
import org.testtask.tgads.service.ModerationService;
import org.testtask.tgads.service.TicketService;
import org.testtask.tgads.service.UserService;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ModerationController {

    private final ModerationService moderationService;
    private final TicketService ticketService;
    private final UserService userService;

    // ==================== ADS SET MODERATION ====================

    /**
     * Get all pending ads sets
     */
    @GetMapping("/adsets/pending")
    public ResponseEntity<List<AdsSet>> getPendingAdsSets() {
        List<AdsSet> adsSets = moderationService.getPendingAdsSets();
        return ResponseEntity.ok(adsSets);
    }

    /**
     * Approve ads set
     */
    @PostMapping("/adsets/{id}/approve")
    public ResponseEntity<AdsSet> approveAdsSet(@PathVariable Long id) {
        try {
            AdsSet adsSet = moderationService.approveAdsSet(id);
            return ResponseEntity.ok(adsSet);
        } catch (Exception e) {
            log.error("Failed to approve ads set", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Reject ads set
     */
    @PostMapping("/adsets/{id}/reject")
    public ResponseEntity<AdsSet> rejectAdsSet(@PathVariable Long id,
                                                @RequestBody Map<String, String> request) {
        try {
            String reason = request.get("reason");
            AdsSet adsSet = moderationService.rejectAdsSet(id, reason);
            return ResponseEntity.ok(adsSet);
        } catch (Exception e) {
            log.error("Failed to reject ads set", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Request revision for ads set
     */
    @PostMapping("/adsets/{id}/revision")
    public ResponseEntity<AdsSet> requestRevision(@PathVariable Long id,
                                                   @RequestBody Map<String, String> request) {
        try {
            String comment = request.get("comment");
            AdsSet adsSet = moderationService.requestRevision(id, comment);
            return ResponseEntity.ok(adsSet);
        } catch (Exception e) {
            log.error("Failed to request revision", e);
            return ResponseEntity.badRequest().build();
        }
    }

    // ==================== TICKET MANAGEMENT ====================

    /**
     * Get all tickets
     */
    @GetMapping("/tickets")
    public ResponseEntity<List<Ticket>> getAllTickets() {
        List<Ticket> tickets = ticketService.getAllTickets();
        return ResponseEntity.ok(tickets);
    }

    /**
     * Get open tickets
     */
    @GetMapping("/tickets/open")
    public ResponseEntity<List<Ticket>> getOpenTickets() {
        List<Ticket> tickets = ticketService.getOpenTickets();
        return ResponseEntity.ok(tickets);
    }

    /**
     * Get ticket by ID
     */
    @GetMapping("/tickets/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable Long id) {
        try {
            Ticket ticket = ticketService.getTicketById(id);
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Reply to ticket
     */
    @PostMapping("/tickets/{id}/reply")
    public ResponseEntity<Ticket> replyToTicket(@PathVariable Long id,
                                                 @RequestBody Map<String, String> request) {
        try {
            String reply = request.get("reply");
            Ticket ticket = ticketService.replyToTicket(id, reply);
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            log.error("Failed to reply to ticket", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update ticket status
     */
    @PutMapping("/tickets/{id}/status")
    public ResponseEntity<Ticket> updateTicketStatus(@PathVariable Long id,
                                                      @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            Ticket ticket = ticketService.updateTicketStatus(id, status);
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            log.error("Failed to update ticket status", e);
            return ResponseEntity.badRequest().build();
        }
    }

    // ==================== USER MANAGEMENT ====================

    /**
     * Set user as admin
     */
    @PostMapping("/users/{telegramId}/admin")
    public ResponseEntity<Void> setAdmin(@PathVariable Long telegramId,
                                          @RequestBody Map<String, Boolean> request) {
        try {
            Boolean isAdmin = request.get("isAdmin");
            userService.setAdmin(telegramId, isAdmin != null && isAdmin);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Failed to set admin status", e);
            return ResponseEntity.badRequest().build();
        }
    }
}
