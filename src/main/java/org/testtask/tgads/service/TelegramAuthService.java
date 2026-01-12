package org.testtask.tgads.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.testtask.tgads.entity.User;
import org.testtask.tgads.repository.UserRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramAuthService {

    private final UserRepository userRepository;

    @Value("${telegram.bot.token}")
    private String botToken;

    /**
     * Validates Telegram Mini App initData and returns/creates user
     */
    public User authenticateByInitData(String initData) {
        log.debug("Authenticating user with initData");
        
        // Parse initData
        Map<String, String> params = parseInitData(initData);
        
        // Validate hash
        if (!validateHash(params)) {
            throw new RuntimeException("Invalid initData hash");
        }
        
        // Extract user data
        String userJson = params.get("user");
        if (userJson == null) {
            throw new RuntimeException("No user data in initData");
        }
        
        // Parse user JSON manually (simple parsing for MVP)
        Map<String, Object> userData = parseUserJson(userJson);
        
        Long telegramId = ((Number) userData.get("id")).longValue();
        String username = (String) userData.getOrDefault("username", null);
        String firstName = (String) userData.getOrDefault("first_name", null);
        String lastName = (String) userData.getOrDefault("last_name", null);
        String photoUrl = (String) userData.getOrDefault("photo_url", null);
        String languageCode = (String) userData.getOrDefault("language_code", null);
        
        // Find or create user
        return userRepository.findByTelegramId(telegramId)
                .map(existingUser -> {
                    // Update user info
                    existingUser.setUsername(username);
                    existingUser.setFirstName(firstName);
                    existingUser.setLastName(lastName);
                    existingUser.setPhotoUrl(photoUrl);
                    existingUser.setLanguageCode(languageCode);
                    return userRepository.save(existingUser);
                })
                .orElseGet(() -> {
                    // Create new user
                    User newUser = User.builder()
                            .telegramId(telegramId)
                            .username(username)
                            .firstName(firstName)
                            .lastName(lastName)
                            .photoUrl(photoUrl)
                            .languageCode(languageCode)
                            .build();
                    log.info("Created new user with telegramId: {}", telegramId);
                    return userRepository.save(newUser);
                });
    }

    /**
     * Simplified auth for development/testing - creates user by telegramId
     */
    public User authenticateByTelegramId(Long telegramId, String username, String firstName) {
        return userRepository.findByTelegramId(telegramId)
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .telegramId(telegramId)
                            .username(username)
                            .firstName(firstName)
                            .build();
                    log.info("Created new user with telegramId: {}", telegramId);
                    return userRepository.save(newUser);
                });
    }

    private Map<String, String> parseInitData(String initData) {
        Map<String, String> params = new HashMap<>();
        String[] pairs = initData.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String key = pair.substring(0, idx);
                String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                params.put(key, value);
            }
        }
        return params;
    }

    private boolean validateHash(Map<String, String> params) {
        String receivedHash = params.get("hash");
        if (receivedHash == null) {
            return false;
        }

        try {
            // Create data-check-string
            List<String> sortedParams = new ArrayList<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (!entry.getKey().equals("hash")) {
                    sortedParams.add(entry.getKey() + "=" + entry.getValue());
                }
            }
            Collections.sort(sortedParams);
            String dataCheckString = String.join("\n", sortedParams);

            // Create secret key
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    "WebAppData".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256Hmac.init(secretKeySpec);
            byte[] secretKey = sha256Hmac.doFinal(botToken.getBytes(StandardCharsets.UTF_8));

            // Calculate hash
            sha256Hmac = Mac.getInstance("HmacSHA256");
            sha256Hmac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            byte[] hash = sha256Hmac.doFinal(dataCheckString.getBytes(StandardCharsets.UTF_8));

            // Convert to hex
            StringBuilder hexHash = new StringBuilder();
            for (byte b : hash) {
                hexHash.append(String.format("%02x", b));
            }

            return hexHash.toString().equals(receivedHash);
        } catch (Exception e) {
            log.error("Error validating hash", e);
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseUserJson(String json) {
        // Simple JSON parsing for MVP (without external library)
        Map<String, Object> result = new HashMap<>();
        
        json = json.trim();
        if (json.startsWith("{") && json.endsWith("}")) {
            json = json.substring(1, json.length() - 1);
        }
        
        // Split by comma, but not inside quotes
        List<String> pairs = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (char c : json.toCharArray()) {
            if (c == '"' && (current.length() == 0 || current.charAt(current.length() - 1) != '\\')) {
                inQuotes = !inQuotes;
            }
            if (c == ',' && !inQuotes) {
                pairs.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) {
            pairs.add(current.toString().trim());
        }
        
        for (String pair : pairs) {
            int colonIdx = pair.indexOf(':');
            if (colonIdx > 0) {
                String key = pair.substring(0, colonIdx).trim().replace("\"", "");
                String value = pair.substring(colonIdx + 1).trim();
                
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    result.put(key, value.substring(1, value.length() - 1));
                } else if (value.equals("true")) {
                    result.put(key, true);
                } else if (value.equals("false")) {
                    result.put(key, false);
                } else {
                    try {
                        result.put(key, Long.parseLong(value));
                    } catch (NumberFormatException e) {
                        result.put(key, value);
                    }
                }
            }
        }
        
        return result;
    }
}
