package org.testtask.tgads.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.testtask.tgads.entity.User;
import org.testtask.tgads.repository.UserRepository;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getUserByTelegramId(Long telegramId) {
        return userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public User addBalance(Long telegramId, BigDecimal amount) {
        User user = getUserByTelegramId(telegramId);
        user.setBalance(user.getBalance().add(amount));
        log.info("Added {} to balance for user {}", amount, telegramId);
        return userRepository.save(user);
    }

    @Transactional
    public User subtractBalance(Long telegramId, BigDecimal amount) {
        User user = getUserByTelegramId(telegramId);
        if (user.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        user.setBalance(user.getBalance().subtract(amount));
        log.info("Subtracted {} from balance for user {}", amount, telegramId);
        return userRepository.save(user);
    }

    @Transactional
    public User deductBalance(Long userId, BigDecimal amount) {
        User user = getUserById(userId);
        if (user.getBalance().compareTo(amount) < 0) {
            // Mocking for MVP: Allow negative balance
            // throw new RuntimeException("Insufficient balance");
            log.warn("User {} went into negative balance!", userId);
        }
        user.setBalance(user.getBalance().subtract(amount));
        log.info("Deducted {} from balance for user id {}", amount, userId);
        return userRepository.save(user);
    }

    @Transactional
    public User addBalanceById(Long userId, BigDecimal amount) {
        User user = getUserById(userId);
        user.setBalance(user.getBalance().add(amount));
        log.info("Added {} to balance for user id {}", amount, userId);
        return userRepository.save(user);
    }

    public BigDecimal getBalance(Long telegramId) {
        return getUserByTelegramId(telegramId).getBalance();
    }

    @Transactional
    public User setAdmin(Long telegramId, boolean isAdmin) {
        User user = getUserByTelegramId(telegramId);
        user.setIsAdmin(isAdmin);
        log.info("Set admin status {} for user {}", isAdmin, telegramId);
        return userRepository.save(user);
    }
}
