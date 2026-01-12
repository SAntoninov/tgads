package org.testtask.tgads.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.testtask.tgads.entity.Ticket;
import org.testtask.tgads.entity.User;
import org.testtask.tgads.repository.TicketRepository;
import org.testtask.tgads.repository.UserRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TelegramBotService telegramBotService;

    @org.springframework.beans.factory.annotation.Value("${telegram.bot.admin-id}")
    private Long adminId;

    @Transactional
    public Ticket createTicket(Long telegramId, String subject, String message) {
        User user = userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Ticket ticket = Ticket.builder()
                .user(user)
                .subject(subject)
                .message(message)
                .status("open")
                .build();

        Ticket saved = ticketRepository.save(ticket);
        log.info("Created ticket {} for user {}", saved.getId(), telegramId);
        
        // Notify admin
        if (adminId != null) {
            telegramBotService.sendSupportNotification(adminId, 
                "🆕 Новый тикет #" + saved.getId() + "\n" +
                "От: @" + (user.getUsername() != null ? user.getUsername() : user.getTelegramId()) + "\n" +
                "Тема: " + subject + "\n" +
                "Сообщение: " + message);
        }
        
        return saved;
    }

    public List<Ticket> getTicketsByTelegramId(Long telegramId) {
        return ticketRepository.findByUserTelegramId(telegramId);
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public List<Ticket> getOpenTickets() {
        return ticketRepository.findByStatus("open");
    }

    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    @Transactional
    public Ticket replyToTicket(Long ticketId, String reply) {
        Ticket ticket = getTicketById(ticketId);
        
        ticket.setAdminReply(reply);
        ticket.setStatus("resolved");
        Ticket saved = ticketRepository.save(ticket);
        
        log.info("Replied to ticket {}", ticketId);
        
        // Notify user via Telegram
        Long userTelegramId = ticket.getUser().getTelegramId();
        telegramBotService.sendSupportNotification(userTelegramId,
                "📩 Ответ на ваш тикет:\n\n" + 
                "Тема: " + ticket.getSubject() + "\n" +
                "Ответ: " + reply);
        
        return saved;
    }

    @Transactional
    public Ticket updateTicketStatus(Long ticketId, String status) {
        Ticket ticket = getTicketById(ticketId);
        ticket.setStatus(status);
        return ticketRepository.save(ticket);
    }
}
