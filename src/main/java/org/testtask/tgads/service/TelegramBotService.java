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

    private final org.testtask.tgads.repository.UserRepository userRepository;
    private TelegramBot bot;

    @PostConstruct
    public void init() {
        if (botToken != null && !botToken.equals("your-bot-token-here")) {
            this.bot = new TelegramBot(botToken);
            
            this.bot.setUpdatesListener(updates -> {
                for (com.pengrad.telegrambot.model.Update update : updates) {
                    // Handle text messages
                    if (update.message() != null && update.message().text() != null) {
                        String text = update.message().text();
                        Long chatId = update.message().chat().id();
                        
                        if ("/start".equals(text)) {
                            handleStartCommand(chatId, update.message().from());
                        }
                    }
                    
                    // Handle callback queries (buttons)
                    if (update.callbackQuery() != null) {
                        handleCallbackQuery(update.callbackQuery());
                    }
                }
                return com.pengrad.telegrambot.UpdatesListener.CONFIRMED_UPDATES_ALL;
            });
            
            log.info("Telegram bot initialized with updates listener");
        } else {
            log.warn("Telegram bot token not configured, bot disabled");
        }
    }

    private void handleStartCommand(Long chatId, com.pengrad.telegrambot.model.User telegramUser) {
        // Register user if not exists
        if (!userRepository.existsByTelegramId(telegramUser.id())) {
            org.testtask.tgads.entity.User newUser = org.testtask.tgads.entity.User.builder()
                    .telegramId(telegramUser.id())
                    .username(telegramUser.username())
                    .firstName(telegramUser.firstName())
                    .lastName(telegramUser.lastName())
                    .build();
            userRepository.save(newUser);
            log.info("New user registered via bot: {}", telegramUser.id());
        }
        
        sendWelcomeMessage(chatId, telegramUser.firstName());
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

    private org.testtask.tgads.service.ModerationService moderationService;

    @org.springframework.beans.factory.annotation.Autowired
    public void setModerationService(@org.springframework.context.annotation.Lazy org.testtask.tgads.service.ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    private void handleCallbackQuery(com.pengrad.telegrambot.model.CallbackQuery callbackQuery) {
        String data = callbackQuery.data();
        Long chatId = callbackQuery.message().chat().id();
        Integer messageId = callbackQuery.message().messageId();
        
        try {
            if (data.startsWith("approve_")) {
                Long adsSetId = Long.parseLong(data.substring("approve_".length()));
                moderationService.approveAdsSet(adsSetId);
                answerCallback(callbackQuery.id(), "✅ Адсет одобрен");
                editMessage(chatId, messageId, "✅ Адсет #" + adsSetId + " одобрен!");
            } else if (data.startsWith("reject_")) {
                Long adsSetId = Long.parseLong(data.substring("reject_".length()));
                moderationService.rejectAdsSet(adsSetId, "Нарушение правил (авто-ответ)"); // Simplified for MVP
                answerCallback(callbackQuery.id(), "❌ Адсет отклонен");
                editMessage(chatId, messageId, "❌ Адсет #" + adsSetId + " отклонен.");
            } else if (data.startsWith("revision_")) {
                Long adsSetId = Long.parseLong(data.substring("revision_".length()));
                moderationService.requestRevision(adsSetId, "Исправьте текст (авто-ответ)"); // Simplified for MVP
                answerCallback(callbackQuery.id(), "✏️ Отправлен на доработку");
                editMessage(chatId, messageId, "✏️ Адсет #" + adsSetId + " отправлен на доработку.");
            }
        } catch (Exception e) {
            log.error("Error handling callback", e);
            answerCallback(callbackQuery.id(), "Ошибка обработки");
        }
    }

    private void answerCallback(String callbackQueryId, String text) {
        try {
            bot.execute(new com.pengrad.telegrambot.request.AnswerCallbackQuery(callbackQueryId).text(text));
        } catch (Exception e) {
            log.error("Error answering callback", e);
        }
    }

    private void editMessage(Long chatId, Integer messageId, String text) {
        try {
            bot.execute(new com.pengrad.telegrambot.request.EditMessageText(chatId, messageId, text));
        } catch (Exception e) {
            log.error("Error editing message", e);
        }
    }

    public TelegramBot getBot() {
        return bot;
    }
}
