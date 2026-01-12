package org.testtask.tgads.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.testtask.tgads.entity.Campaign;

import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    
    List<Campaign> findByUserId(Long userId);
    
    List<Campaign> findByUserIdAndStatus(Long userId, String status);
    
    List<Campaign> findByUserTelegramId(Long telegramId);
}
