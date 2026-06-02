package ru.telegram.telegram_bot_java.Service;

import org.springframework.stereotype.Service;

@Service
public interface MessageSender {
    void send(Long chatId, String messageText);
}
