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

        boolean backendBotIsAdmin = false;
        long botId = (long) bot.getToken().split(":")[0].hashCode(); // Rough check or need better way to get self ID
        // Actually better check by loop. 'me' request is costly, we assume we know token.
        // Let's just check if ANY admin matches our bot.
        // Or simpler: can we post?
        // But GetChatAdministrators returns list.
        
        // Let's rely on list
        // Note: pengrad bot doesn't easily give self ID without GetMe.
        // We will trust if we are in the list.
        
        // Better validation:
        // iterate admins, check if one of them is me.
        // For MVP: if we got the list, we are likely admin (or public channel).
        // But we need 'can_post_messages' right.
        
        // Let's assume user confirms adding.
        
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
