package org.testtask.tgads.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.testtask.tgads.entity.Ticket;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByUserId(Long userId);
    
    List<Ticket> findByUserTelegramId(Long telegramId);
    
    List<Ticket> findByStatus(String status);
    
    List<Ticket> findByUserIdAndStatus(Long userId, String status);
}
