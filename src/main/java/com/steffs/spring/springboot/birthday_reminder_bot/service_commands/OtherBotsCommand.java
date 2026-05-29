package com.steffs.spring.springboot.birthday_reminder_bot.service_commands;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

@Service
public class OtherBotsCommand implements Command, CommonSendMessagesMethods {

    @Override
    public void commandExecute(Bot bot, Update update){
        String text = String.format(MessageTemplates.otherBotsCommandMessage,
                update.getMessage().getFrom().getFirstName());

        sendText(bot, update.getMessage().getChatId(), text);
    }
}
