package org.testtask.tgads.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SendPhoto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.testtask.tgads.entity.AdsSet;
import org.testtask.tgads.entity.Campaign;
import org.testtask.tgads.entity.Channel;
import org.testtask.tgads.repository.AdsSetRepository;
import org.testtask.tgads.repository.CampaignRepository;
import org.testtask.tgads.repository.ChannelRepository;

import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdDispatcherService {

    private final AdsSetRepository adsSetRepository;
    private final CampaignRepository campaignRepository;
    private final ChannelRepository channelRepository;
    private final TelegramBotService telegramBotService;
    private final UserService userService;

    private final Random random = new Random();

    // Run every 15 minutes
    @Scheduled(fixedRate = 900000)
    public void scheduledDispatch() {
        log.info("Starting scheduled ad dispatch...");
        dispatchAds();
    }

    @Transactional
    public void dispatchAds() {
        TelegramBot bot = telegramBotService.getBot();
        if (bot == null) return;

        // 1. Get Active Channels
        List<Channel> channels = channelRepository.findByStatus("active");
        if (channels.isEmpty()) {
            log.info("No active channels found");
            return;
        }

        // 2. Get Approved Ads from Active Campaigns
        // Simplified: just get ALL approved ads for now. Ideally should filter by campaign status and budget.
        // For MVP we just pick APPROVED ads.
        List<AdsSet> approvedAds = adsSetRepository.findByStatus("approved");
        
        if (approvedAds.isEmpty()) {
            log.info("No approved ads found");
            return;
        }

        log.info("Found {} active channels and {} approved ads", channels.size(), approvedAds.size());

        // Simple dispatch logic: Pick 1 random ad for each channel (if budget allows)
        for (Channel channel : channels) {
            try {
                // Random ad
                AdsSet ad = approvedAds.get(random.nextInt(approvedAds.size()));
                Campaign campaign = ad.getCampaign();

                // Check Budget
                if (campaign.getTotalBudget().compareTo(BigDecimal.ONE) < 0) { // Min 1.00 cost
                    log.warn("Campaign {} has insufficient budget", campaign.getId());
                    continue;
                }

                // Process Payment (Mock: Cost 1.00)
                BigDecimal cost = new BigDecimal("1.00");
                userService.deductBalance(campaign.getUser().getId(), cost); // Should be campaign budget ideally, simplifying to User Balance or Campaign Budget field
                
                // Update Campaign Budget
                campaign.setTotalBudget(campaign.getTotalBudget().subtract(cost));
                campaignRepository.save(campaign);

                // Publish to Channel
                log.info("Publishing ad {} to channel {}", ad.getId(), channel.getTitle());
                
                if (ad.getImageFileId() != null) {
                    SendPhoto request = new SendPhoto(channel.getTelegramChatId(), ad.getImageFileId())
                            .caption(ad.getText() + "\n\n" + (ad.getCtaText() != null ? ad.getCtaText() + ": " + ad.getCtaUrl() : ""));
                    bot.execute(request);
                } else {
                    SendMessage request = new SendMessage(channel.getTelegramChatId(), 
                            ad.getText() + "\n\n" + (ad.getCtaText() != null ? ad.getCtaText() + ": " + ad.getCtaUrl() : ""));
                    bot.execute(request);
                }

                // Update Stats
                ad.setImpressions(ad.getImpressions() + 100); // Mock impressions
                adsSetRepository.save(ad);
                
                // Pay the channel owner (Mock: 0.50 share)
                userService.addBalanceById(channel.getUser().getId(), new BigDecimal("0.50"));

            } catch (Exception e) {
                log.error("Failed to dispatch ad to channel {}", channel.getId(), e);
            }
        }
    }
}
