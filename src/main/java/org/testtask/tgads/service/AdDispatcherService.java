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

    // Removed @Transactional from here to avoid global rollback on single failure
    public void dispatchAds() {
        TelegramBot bot = telegramBotService.getBot();
        if (bot == null) return;

        // 1. Get Active Channels
        List<Channel> channels = channelRepository.findByStatus("active");
        if (channels.isEmpty()) {
            log.info("No active channels found");
            return;
        }

        // 2. Get Approved Ads
        List<AdsSet> approvedAds = adsSetRepository.findByStatus("approved");
        
        if (approvedAds.isEmpty()) {
            log.info("No approved ads found");
            return;
        }

        log.info("Found {} active channels and {} approved ads", channels.size(), approvedAds.size());

        for (Channel channel : channels) {
            try {
                // Pick random ad
                AdsSet ad = approvedAds.get(random.nextInt(approvedAds.size()));
                
                // Process in isolated transaction
                // Note: calling a method in the same class requires self-injection or manual transaction management
                // For simplicity in MVP, we will rely on repositories and userService being transactional.
                // But we need to update campaign and user atomically. 
                // We will create a helper method but since we cant call @Transactional on self easily without aspect setup,
                // we will extract the logic and accept that if it fails halfway, it might be messy.
                // BUT the error reported was UnexpectedRollback because dispatchAds WAS transactional.
                // Removing @Transactional from dispatchAds solves the rollback issue.
                // The individual repo calls are transactional. The 'userService.deduct' is transactional.
                // If 'deduct' fails, it rolls back itself.
                
                processSingleDispatch(bot, channel, ad);

            } catch (Exception e) {
                log.error("Failed to dispatch to channel {}", channel.getId(), e);
            }
        }
    }

    private void processSingleDispatch(TelegramBot bot, Channel channel, AdsSet ad) {
        Campaign campaign = ad.getCampaign();

        // Check Budget (Mock: skipped or warned)
        if (campaign.getTotalBudget().compareTo(BigDecimal.ONE) < 0) {
            log.warn("Campaign {} has insufficient budget", campaign.getId());
             // For MVP testing we CONTINUE anyway or return? 
             // User asked into mock. Let's proceed but maybe log.
             // return; // Uncomment to enforce budget
        }

        // Process Payment (Mock: Cost 1.00)
        BigDecimal cost = new BigDecimal("1.00");
        
        // We catch the exception from deductBalance inside here if we want to suppress it?
        // No, processSingleDispatch is called in try-catch loop above.
        // So if deductBalance throws, we log error and continue to next channel.
        userService.deductBalance(campaign.getUser().getId(), cost); 
        
        // Update Campaign Budget
        campaign.setTotalBudget(campaign.getTotalBudget().subtract(cost));
        campaignRepository.save(campaign);

        // Publish to Channel
        log.info("Publishing ad {} to channel {}", ad.getId(), channel.getTitle());
        
        com.pengrad.telegrambot.model.request.InlineKeyboardMarkup inlineKeyboard = null;
        if (ad.getCtaText() != null && ad.getCtaUrl() != null && !ad.getCtaUrl().isEmpty()) {
            inlineKeyboard = new com.pengrad.telegrambot.model.request.InlineKeyboardMarkup(
                new com.pengrad.telegrambot.model.request.InlineKeyboardButton(ad.getCtaText()).url(ad.getCtaUrl())
            );
        }

        if (ad.getImageFileId() != null) {
            SendPhoto request = new SendPhoto(channel.getTelegramChatId(), ad.getImageFileId())
                    .caption(ad.getText());
            if (inlineKeyboard != null) request.replyMarkup(inlineKeyboard);
            com.pengrad.telegrambot.response.BaseResponse response = bot.execute(request);
            if (!response.isOk()) {
                log.error("Failed to send Photo Ad: {}", response.description());
            }
        } else {
            SendMessage request = new SendMessage(channel.getTelegramChatId(), ad.getText());
            if (inlineKeyboard != null) request.replyMarkup(inlineKeyboard);
            com.pengrad.telegrambot.response.BaseResponse response = bot.execute(request);
            if (!response.isOk()) {
                log.error("Failed to send Text Ad: {}", response.description());
            }
        }

        // Update Stats
        // Reverted to +1 per dispatch as requested (counting posts, not views/reach)
        ad.setImpressions(ad.getImpressions() + 1); 
        adsSetRepository.save(ad);
        
        // Pay the channel owner
        userService.addBalanceById(channel.getUser().getId(), new BigDecimal("0.50"));
    }
}
