package org.testtask.tgads.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.testtask.tgads.entity.Channel;
import java.util.List;
import java.util.Optional;

public interface ChannelRepository extends JpaRepository<Channel, Long> {
    List<Channel> findByUserId(Long userId);
    Optional<Channel> findByTelegramChatId(Long telegramChatId);
    boolean existsByTelegramChatId(Long telegramChatId);
    List<Channel> findByStatus(String status);
}
