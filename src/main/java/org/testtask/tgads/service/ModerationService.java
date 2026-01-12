package org.testtask.tgads.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.testtask.tgads.entity.AdsSet;
import org.testtask.tgads.repository.AdsSetRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModerationService {

    private final AdsSetRepository adsSetRepository;
    private final TelegramBotService telegramBotService;

    public List<AdsSet> getPendingAdsSets() {
        return adsSetRepository.findByStatus("on_moderation");
    }

    @Transactional
    public AdsSet approveAdsSet(Long adsSetId) {
        AdsSet adsSet = adsSetRepository.findById(adsSetId)
                .orElseThrow(() -> new RuntimeException("Ads set not found"));
        
        adsSet.setStatus("approved");
        adsSet.setModeratorComment(null);
        AdsSet saved = adsSetRepository.save(adsSet);
        
        log.info("Ads set {} approved", adsSetId);
        
        // Notify user via Telegram
        Long userTelegramId = adsSet.getCampaign().getUser().getTelegramId();
        telegramBotService.sendModerationNotification(userTelegramId, 
                "✅ Ваш адсет одобрен!\n\nКампания: " + adsSet.getCampaign().getName() + 
                "\nТекст: " + adsSet.getText());
        
        return saved;
    }

    @Transactional
    public AdsSet rejectAdsSet(Long adsSetId, String reason) {
        AdsSet adsSet = adsSetRepository.findById(adsSetId)
                .orElseThrow(() -> new RuntimeException("Ads set not found"));
        
        adsSet.setStatus("rejected");
        adsSet.setModeratorComment(reason);
        AdsSet saved = adsSetRepository.save(adsSet);
        
        log.info("Ads set {} rejected: {}", adsSetId, reason);
        
        // Notify user via Telegram
        Long userTelegramId = adsSet.getCampaign().getUser().getTelegramId();
        telegramBotService.sendModerationNotification(userTelegramId, 
                "❌ Ваш адсет отклонён.\n\nКампания: " + adsSet.getCampaign().getName() + 
                "\nПричина: " + reason);
        
        return saved;
    }

    @Transactional
    public AdsSet requestRevision(Long adsSetId, String comment) {
        AdsSet adsSet = adsSetRepository.findById(adsSetId)
                .orElseThrow(() -> new RuntimeException("Ads set not found"));
        
        adsSet.setStatus("needs_revision");
        adsSet.setModeratorComment(comment);
        AdsSet saved = adsSetRepository.save(adsSet);
        
        log.info("Ads set {} needs revision: {}", adsSetId, comment);
        
        // Notify user via Telegram
        Long userTelegramId = adsSet.getCampaign().getUser().getTelegramId();
        telegramBotService.sendModerationNotification(userTelegramId, 
                "✏️ Ваш адсет требует доработки.\n\nКампания: " + adsSet.getCampaign().getName() + 
                "\nКомментарий модератора: " + comment);
        
        return saved;
    }
}
