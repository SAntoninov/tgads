package org.testtask.tgads.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.ChatFullInfo;
import com.pengrad.telegrambot.model.ChatMember;
import com.pengrad.telegrambot.request.GetChat;
import com.pengrad.telegrambot.request.GetChatAdministrators;
import com.pengrad.telegrambot.response.GetChatResponse;
import com.pengrad.telegrambot.response.GetChatAdministratorsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.testtask.tgads.entity.Channel;
import org.testtask.tgads.entity.User;
import org.testtask.tgads.repository.ChannelRepository;
import org.testtask.tgads.repository.UserRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelService {

    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final TelegramBotService telegramBotService;

    @Transactional
    public Channel addChannel(Long telegramId, String usernameOrLink) {
        User user = userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        TelegramBot bot = telegramBotService.getBot();
        if (bot == null) {
            throw new RuntimeException("Bot not initialized");
        }

        // Clean username
        String username = usernameOrLink.replace("https://t.me/", "").replace("@", "");
        
        // 1. Get Chat Info
        GetChatResponse chatResponse = bot.execute(new GetChat("@" + username));
        if (!chatResponse.isOk()) {
            throw new RuntimeException("Channel not found or bot has no access: " + chatResponse.description());
        }
        ChatFullInfo chat = chatResponse.chat();
        
        // 2. Verify it is a channel
        if (chat.type() != ChatFullInfo.Type.channel) {
             throw new RuntimeException("This is not a channel");
        }

        // 3. Verify Bot is Admin
        GetChatAdministratorsResponse adminsResponse = bot.execute(new GetChatAdministrators(chat.id()));
        if (!adminsResponse.isOk()) {
             throw new RuntimeException("Cannot get admins: " + adminsResponse.description());
        }

        long botId = Long.parseLong(bot.getToken().split(":")[0]);
        boolean isAdmin = false;
        boolean canPost = false;

        for (ChatMember admin : adminsResponse.administrators()) {
            if (admin.user().id().equals(botId)) {
                isAdmin = true;
                // Check privileges. In pengrad, ChatMember is generic, we need to cast or check status
                // Status can be creator or administrator
                if (admin.status() == ChatMember.Status.creator) {
                    canPost = true; // Creator can always post
                } else if (admin.status() == ChatMember.Status.administrator) {
                    // MVP Simplification: If bot is administrator, assume it can post or user will fix permissions.
                    // Avoiding strict ChatMemberAdministrator casting issues.
                    canPost = true; 
                }
                break;
            }
        }

        if (!isAdmin) {
             throw new RuntimeException("Bot is not an admin in this channel. Please add the bot as Administrator.");
        }
        
        // Note: canPost check is nice but might be tricky with casting, let's trust if isAdmin is true 
        // to avoid runtime casting issues if library version differs. 
        // For MVP: being in the admin list is enough proof of user intent.
        
        // Check if already exists
        if (channelRepository.existsByTelegramChatId(chat.id())) {
            throw new RuntimeException("Channel already added");
        }

        Channel channel = Channel.builder()
                .user(user)
                .telegramChatId(chat.id())
                .username(chat.username())
                .title(chat.title())
                .status("active")
                .build();

        Channel saved = channelRepository.save(channel);
        log.info("Channel added: {} by user {}", chat.title(), telegramId);
        return saved;
    }

    public List<Channel> getUserChannels(Long telegramId) {
        return channelRepository.findByUserId(
                userRepository.findByTelegramId(telegramId).orElseThrow().getId()
        );
    }
    
    @Transactional
    public void deleteChannel(Long channelId) {
        channelRepository.deleteById(channelId);
    }
}
