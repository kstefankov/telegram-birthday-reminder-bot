package com.steffs.spring.springboot.birthday_reminder_bot.handlers;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

//main handler - distributes work between on the basis of action of a user - a message or a click
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActionHandler {

    @Autowired
    CallBackHandler callBackHandler;

    @Autowired
    MessageHandler messageHandler;

    public void handle(Bot bot, Update update) {
        if (update.hasCallbackQuery()){
            callBackHandler.handleCallBackQuery(bot, update);
        }
        else if (update.hasMessage() && update.getMessage().hasText()){
            messageHandler.handleMessage(bot, update);
        }
    }
}
