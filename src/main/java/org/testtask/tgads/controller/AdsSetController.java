package org.testtask.tgads.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.testtask.tgads.entity.AdsSet;
import org.testtask.tgads.service.AdsSetService;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdsSetController {

    private final AdsSetService adsSetService;

    /**
     * Create new ads set for campaign
     */
    @PostMapping("/campaigns/{campaignId}/adsets")
    public ResponseEntity<AdsSet> createAdsSet(@PathVariable Long campaignId,
                                                @RequestBody Map<String, Object> request) {
        try {
            String text = (String) request.get("text");
            String imageFileId = (String) request.get("imageFileId");
            String ctaText = (String) request.get("ctaText");
            String ctaUrl = (String) request.get("ctaUrl");
            Integer ageFrom = request.get("targetingAgeFrom") != null 
                    ? ((Number) request.get("targetingAgeFrom")).intValue() : null;
            Integer ageTo = request.get("targetingAgeTo") != null 
                    ? ((Number) request.get("targetingAgeTo")).intValue() : null;
            String gender = (String) request.get("targetingGender");
            
            @SuppressWarnings("unchecked")
            List<String> interests = (List<String>) request.get("interests");

            AdsSet adsSet = adsSetService.createAdsSet(campaignId, text, imageFileId,
                    ctaText, ctaUrl, ageFrom, ageTo, gender, interests);
            return ResponseEntity.ok(adsSet);
        } catch (Exception e) {
            log.error("Failed to create ads set", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all my ads sets
     */
    @GetMapping("/adsets/my")
    public ResponseEntity<List<AdsSet>> getMyAdsSets(@RequestHeader("X-Telegram-Id") Long telegramId) {
        List<AdsSet> adsSets = adsSetService.getAdsSetsByTelegramId(telegramId);
        return ResponseEntity.ok(adsSets);
    }

    /**
     * Get ads sets by campaign
     */
    @GetMapping("/campaigns/{campaignId}/adsets")
    public ResponseEntity<List<AdsSet>> getAdsSetsByCampaign(@PathVariable Long campaignId) {
        List<AdsSet> adsSets = adsSetService.getAdsSetsByCampaignId(campaignId);
        return ResponseEntity.ok(adsSets);
    }

    /**
     * Get ads set by ID
     */
    @GetMapping("/adsets/{id}")
    public ResponseEntity<AdsSet> getAdsSet(@PathVariable Long id) {
        try {
            AdsSet adsSet = adsSetService.getAdsSetById(id);
            return ResponseEntity.ok(adsSet);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Update ads set
     */
    @PutMapping("/adsets/{id}")
    public ResponseEntity<AdsSet> updateAdsSet(@PathVariable Long id,
                                                @RequestBody Map<String, Object> request) {
        try {
            String text = (String) request.get("text");
            String imageFileId = (String) request.get("imageFileId");
            String ctaText = (String) request.get("ctaText");
            String ctaUrl = (String) request.get("ctaUrl");
            Integer ageFrom = request.get("targetingAgeFrom") != null 
                    ? ((Number) request.get("targetingAgeFrom")).intValue() : null;
            Integer ageTo = request.get("targetingAgeTo") != null 
                    ? ((Number) request.get("targetingAgeTo")).intValue() : null;
            String gender = (String) request.get("targetingGender");
            
            @SuppressWarnings("unchecked")
            List<String> interests = (List<String>) request.get("interests");

            AdsSet adsSet = adsSetService.updateAdsSet(id, text, imageFileId,
                    ctaText, ctaUrl, ageFrom, ageTo, gender, interests);
            return ResponseEntity.ok(adsSet);
        } catch (Exception e) {
            log.error("Failed to update ads set", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Submit ads set for moderation
     */
    @PostMapping("/adsets/{id}/submit")
    public ResponseEntity<AdsSet> submitForModeration(@PathVariable Long id) {
        try {
            AdsSet adsSet = adsSetService.submitForModeration(id);
            return ResponseEntity.ok(adsSet);
        } catch (Exception e) {
            log.error("Failed to submit ads set for moderation", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Delete ads set
     */
    @DeleteMapping("/adsets/{id}")
    public ResponseEntity<Void> deleteAdsSet(@PathVariable Long id) {
        try {
            adsSetService.deleteAdsSet(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
