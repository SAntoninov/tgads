package org.testtask.tgads.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ads_sets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdsSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Campaign campaign;

    @Column(name = "text", nullable = false, length = 180)
    private String text;

    @Column(name = "image_file_id")
    private String imageFileId;

    @Column(name = "cta_text", length = 64)
    private String ctaText;

    @Column(name = "cta_url", length = 512)
    private String ctaUrl;

    @Column(name = "targeting_age_from")
    private Integer targetingAgeFrom;

    @Column(name = "targeting_age_to")
    private Integer targetingAgeTo;

    @Column(name = "targeting_gender")
    @Builder.Default
    private String targetingGender = "all";

    @Column(name = "interests", columnDefinition = "text[]")
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Builder.Default
    private List<String> interests = new ArrayList<>();

    @Column(name = "status")
    @Builder.Default
    private String status = "draft";

    @Column(name = "moderator_comment")
    private String moderatorComment;

    @Column(name = "impressions")
    @Builder.Default
    private Long impressions = 0L;

    @Column(name = "clicks")
    @Builder.Default
    private Long clicks = 0L;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @com.fasterxml.jackson.annotation.JsonProperty("campaignId")
    public Long getCampaignId() {
        return campaign != null ? campaign.getId() : null;
    }
}
