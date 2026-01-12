package org.testtask.tgads.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.testtask.tgads.entity.AdsSet;
import org.testtask.tgads.entity.Campaign;
import org.testtask.tgads.repository.AdsSetRepository;
import org.testtask.tgads.repository.CampaignRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdsSetService {

    private final AdsSetRepository adsSetRepository;
    private final CampaignRepository campaignRepository;

    @Transactional
    public AdsSet createAdsSet(Long campaignId, String text, String imageFileId,
                                String ctaText, String ctaUrl,
                                Integer ageFrom, Integer ageTo, String gender,
                                List<String> interests) {
        
        if (text != null && text.length() > 180) {
            throw new RuntimeException("Text must be 180 characters or less");
        }

        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));

        AdsSet adsSet = AdsSet.builder()
                .campaign(campaign)
                .text(text)
                .imageFileId(imageFileId)
                .ctaText(ctaText)
                .ctaUrl(ctaUrl)
                .targetingAgeFrom(ageFrom)
                .targetingAgeTo(ageTo)
                .targetingGender(gender != null ? gender : "all")
                .interests(interests != null ? interests : List.of())
                .status("draft")
                .build();

        AdsSet saved = adsSetRepository.save(adsSet);
        log.info("Created ads set {} for campaign {}", saved.getId(), campaignId);
        return saved;
    }

    @org.springframework.beans.factory.annotation.Value("${telegram.bot.admin-id}")
    private Long adminId;

    private final TelegramBotService telegramBotService;

    @Transactional
    public AdsSet submitForModeration(Long adsSetId) {
        AdsSet adsSet = getAdsSetById(adsSetId);
        
        if (adsSet.getText() == null || adsSet.getText().isEmpty()) {
            throw new RuntimeException("Ads set must have text before submitting");
        }
        
        adsSet.setStatus("on_moderation");
        AdsSet saved = adsSetRepository.save(adsSet);
        log.info("Ads set {} submitted for moderation", adsSetId);
        
        // Notify admin
        if (adminId != null) {
            telegramBotService.sendModerationRequestToAdmin(adminId, saved.getId(),
                    saved.getCampaign().getName(), saved.getText(), saved.getImageFileId());
        }
        
        return saved;
    }

    public AdsSet getAdsSetById(Long id) {
        return adsSetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ads set not found"));
    }

    public List<AdsSet> getAdsSetsByCampaignId(Long campaignId) {
        return adsSetRepository.findByCampaignId(campaignId);
    }

    public List<AdsSet> getAdsSetsByTelegramId(Long telegramId) {
        return adsSetRepository.findByUserTelegramId(telegramId);
    }

    public List<AdsSet> getAdsSetsByUserId(Long userId) {
        return adsSetRepository.findByUserId(userId);
    }

    public List<AdsSet> getPendingModeration() {
        return adsSetRepository.findByStatus("on_moderation");
    }

    @Transactional
    public AdsSet updateAdsSet(Long id, String text, String imageFileId,
                                String ctaText, String ctaUrl,
                                Integer ageFrom, Integer ageTo, String gender,
                                List<String> interests) {
        
        if (text != null && text.length() > 180) {
            throw new RuntimeException("Text must be 180 characters or less");
        }

        AdsSet adsSet = getAdsSetById(id);
        
        if (text != null) adsSet.setText(text);
        if (imageFileId != null) adsSet.setImageFileId(imageFileId);
        if (ctaText != null) adsSet.setCtaText(ctaText);
        if (ctaUrl != null) adsSet.setCtaUrl(ctaUrl);
        if (ageFrom != null) adsSet.setTargetingAgeFrom(ageFrom);
        if (ageTo != null) adsSet.setTargetingAgeTo(ageTo);
        if (gender != null) adsSet.setTargetingGender(gender);
        if (interests != null) adsSet.setInterests(interests);
        
        // Reset to draft if editing after rejection
        if ("needs_revision".equals(adsSet.getStatus()) || "rejected".equals(adsSet.getStatus())) {
            adsSet.setStatus("draft");
        }
        
        return adsSetRepository.save(adsSet);
    }

    @Transactional
    public void deleteAdsSet(Long id) {
        adsSetRepository.deleteById(id);
        log.info("Deleted ads set {}", id);
    }

    public List<AdsSet> getAllAdsSets() {
        return adsSetRepository.findAll();
    }
}
