package org.testtask.tgads.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.WebAppInfo;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.model.request.KeyboardButton;
import com.pengrad.telegrambot.model.request.ReplyKeyboardMarkup;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramBotService {

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.bot.webapp-url}")
    private String webAppUrl;

    private TelegramBot bot;

    @PostConstruct
    public void init() {
        if (botToken != null && !botToken.equals("your-bot-token-here")) {
            this.bot = new TelegramBot(botToken);
            log.info("Telegram bot initialized");
        } else {
            log.warn("Telegram bot token not configured, bot disabled");
        }
    }

    /**
     * Send welcome message with Mini App button
     */
    public void sendWelcomeMessage(Long chatId, String firstName) {
        if (bot == null) {
            log.warn("Bot not initialized, skipping welcome message");
            return;
        }

        String welcomeText = String.format(
                "👋 Привет, %s!\n\n" +
                "Добро пожаловать в Telegram Ads Platform!\n\n" +
                "🎯 Здесь вы можете:\n" +
                "• Создавать рекламные кампании\n" +
                "• Настраивать таргетинг по аудитории\n" +
                "• Отслеживать статистику показов\n" +
                "• Управлять бюджетом\n\n" +
                "Нажмите кнопку ниже, чтобы открыть кабинет:",
                firstName != null ? firstName : "пользователь"
        );

        // Create Web App button
        KeyboardButton webAppButton = new KeyboardButton("🚀 Открыть кабинет")
                .webAppInfo(new WebAppInfo(webAppUrl));
        
        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup(webAppButton)
                .resizeKeyboard(true)
                .oneTimeKeyboard(false);

        SendMessage request = new SendMessage(chatId, welcomeText)
                .replyMarkup(keyboard);

        try {
            SendResponse response = bot.execute(request);
            if (response.isOk()) {
                log.info("Welcome message sent to {}", chatId);
            } else {
                log.error("Failed to send welcome message: {}", response.description());
            }
        } catch (Exception e) {
            log.error("Error sending welcome message", e);
        }
    }

    /**
     * Send moderation notification to user
     */
    public void sendModerationNotification(Long telegramId, String message) {
        if (bot == null) {
            log.warn("Bot not initialized, skipping moderation notification");
            return;
        }

        SendMessage request = new SendMessage(telegramId, message);

        try {
            SendResponse response = bot.execute(request);
            if (response.isOk()) {
                log.info("Moderation notification sent to {}", telegramId);
            } else {
                log.error("Failed to send moderation notification: {}", response.description());
            }
        } catch (Exception e) {
            log.error("Error sending moderation notification", e);
        }
    }

    /**
     * Send support notification to user
     */
    public void sendSupportNotification(Long telegramId, String message) {
        if (bot == null) {
            log.warn("Bot not initialized, skipping support notification");
            return;
        }

        SendMessage request = new SendMessage(telegramId, message);

        try {
            SendResponse response = bot.execute(request);
            if (response.isOk()) {
                log.info("Support notification sent to {}", telegramId);
            } else {
                log.error("Failed to send support notification: {}", response.description());
            }
        } catch (Exception e) {
            log.error("Error sending support notification", e);
        }
    }

    /**
     * Send moderation request to admin with inline buttons
     */
    public void sendModerationRequestToAdmin(Long adminChatId, Long adsSetId, 
                                              String campaignName, String text, String imageFileId) {
        if (bot == null) {
            log.warn("Bot not initialized, skipping moderation request");
            return;
        }

        String messageText = String.format(
                "🆕 Новый адсет на модерацию!\n\n" +
                "📁 Кампания: %s\n" +
                "📝 Текст: %s\n" +
                "🖼 Изображение: %s\n\n" +
                "ID: %d",
                campaignName, text, 
                imageFileId != null ? "прикреплено" : "нет",
                adsSetId
        );

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup(
                new InlineKeyboardButton[] {
                        new InlineKeyboardButton("✅ Одобрить").callbackData("approve_" + adsSetId),
                        new InlineKeyboardButton("❌ Отклонить").callbackData("reject_" + adsSetId),
                        new InlineKeyboardButton("✏️ На доработку").callbackData("revision_" + adsSetId)
                }
        );

        SendMessage request = new SendMessage(adminChatId, messageText)
                .replyMarkup(keyboard);

        try {
            SendResponse response = bot.execute(request);
            if (response.isOk()) {
                log.info("Moderation request sent to admin {}", adminChatId);
            } else {
                log.error("Failed to send moderation request: {}", response.description());
            }
        } catch (Exception e) {
            log.error("Error sending moderation request", e);
        }
    }

    public TelegramBot getBot() {
        return bot;
    }
}
