package org.testtask.tgads.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.testtask.tgads.entity.AdsSet;

import java.util.List;

@Repository
public interface AdsSetRepository extends JpaRepository<AdsSet, Long> {
    
    List<AdsSet> findByCampaignId(Long campaignId);
    
    @Query("SELECT a FROM AdsSet a WHERE a.campaign.user.id = :userId")
    List<AdsSet> findByUserId(Long userId);
    
    @Query("SELECT a FROM AdsSet a WHERE a.campaign.user.telegramId = :telegramId")
    List<AdsSet> findByUserTelegramId(Long telegramId);
    
    List<AdsSet> findByStatus(String status);
    
    @Query("SELECT a FROM AdsSet a WHERE a.campaign.user.id = :userId AND a.status = :status")
    List<AdsSet> findByUserIdAndStatus(Long userId, String status);

    @Query("SELECT a FROM AdsSet a JOIN FETCH a.campaign WHERE a.status = :status")
    List<AdsSet> findWithCampaignByStatus(String status);
}
