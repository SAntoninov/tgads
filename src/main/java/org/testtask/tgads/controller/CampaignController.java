package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.testtask.tgads.entity.Campaign;
import org.testtask.tgads.service.CampaignService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/campaigns")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CampaignController {

    private final CampaignService campaignService;

    /**
     * Create new campaign
     */
    @PostMapping
    public ResponseEntity<Campaign> createCampaign(@RequestHeader("X-Telegram-Id") Long telegramId,
                                                    @RequestBody Map<String, Object> request) {
        try {
            String name = (String) request.get("name");
            BigDecimal totalBudget = request.get("totalBudget") != null 
                    ? new BigDecimal(request.get("totalBudget").toString()) 
                    : null;

            Campaign campaign = campaignService.createCampaign(telegramId, name, totalBudget);
            return ResponseEntity.ok(campaign);
        } catch (Exception e) {
            log.error("Failed to create campaign", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all my campaigns
     */
    @GetMapping
    public ResponseEntity<List<Campaign>> getMyCampaigns(@RequestHeader("X-Telegram-Id") Long telegramId) {
        List<Campaign> campaigns = campaignService.getCampaignsByTelegramId(telegramId);
        return ResponseEntity.ok(campaigns);
    }

    /**
     * Get campaign by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Campaign> getCampaign(@PathVariable Long id) {
        try {
            Campaign campaign = campaignService.getCampaignById(id);
            return ResponseEntity.ok(campaign);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Update campaign
     */
    @PutMapping("/{id}")
    public ResponseEntity<Campaign> updateCampaign(@PathVariable Long id,
                                                    @RequestBody Map<String, Object> request) {
        try {
            String name = (String) request.get("name");
            BigDecimal totalBudget = request.get("totalBudget") != null 
                    ? new BigDecimal(request.get("totalBudget").toString()) 
                    : null;
            String status = (String) request.get("status");

            Campaign campaign = campaignService.updateCampaign(id, name, totalBudget, status);
            return ResponseEntity.ok(campaign);
        } catch (Exception e) {
            log.error("Failed to update campaign", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Delete campaign
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable Long id) {
        try {
            campaignService.deleteCampaign(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
