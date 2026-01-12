package org.testtask.tgads.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.testtask.tgads.entity.Campaign;
import org.testtask.tgads.entity.User;
import org.testtask.tgads.repository.CampaignRepository;
import org.testtask.tgads.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final UserRepository userRepository;

    @Transactional
    public Campaign createCampaign(Long telegramId, String name, BigDecimal totalBudget) {
        User user = userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Campaign campaign = Campaign.builder()
                .user(user)
                .name(name)
                .totalBudget(totalBudget != null ? totalBudget : BigDecimal.ZERO)
                .status("draft")
                .build();

        Campaign saved = campaignRepository.save(campaign);
        log.info("Created campaign '{}' for user {}", name, telegramId);
        return saved;
    }

    public List<Campaign> getCampaignsByTelegramId(Long telegramId) {
        return campaignRepository.findByUserTelegramId(telegramId);
    }

    public List<Campaign> getCampaignsByUserId(Long userId) {
        return campaignRepository.findByUserId(userId);
    }

    public Campaign getCampaignById(Long id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));
    }

    @Transactional
    public Campaign updateCampaign(Long id, String name, BigDecimal totalBudget, String status) {
        Campaign campaign = getCampaignById(id);
        
        if (name != null) {
            campaign.setName(name);
        }
        if (totalBudget != null) {
            campaign.setTotalBudget(totalBudget);
        }
        if (status != null) {
            campaign.setStatus(status);
        }
        
        return campaignRepository.save(campaign);
    }

    @Transactional
    public void deleteCampaign(Long id) {
        campaignRepository.deleteById(id);
        log.info("Deleted campaign {}", id);
    }

    public List<Campaign> getAllCampaigns() {
        return campaignRepository.findAll();
    }
}
