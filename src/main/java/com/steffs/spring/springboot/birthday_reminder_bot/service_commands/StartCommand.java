package com.steffs.spring.springboot.birthday_reminder_bot.service_commands;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import com.steffs.spring.springboot.birthday_reminder_bot.enums.Commands;
import com.steffs.spring.springboot.birthday_reminder_bot.enums.TbUserStates;
import com.steffs.spring.springboot.birthday_reminder_bot.executor.DBExecutor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

@Service
public class StartCommand implements Command, CommandsList, CommonSendMessagesMethods {

    @Override
    public void commandExecute(Bot bot, Update update) {
        DBExecutor dbExecutor = bot.getDbExecutor();
        Long chatId = update.getMessage().getChatId();
        bot.getTbUserStatesMap().putIfAbsent(chatId, TbUserStates.PROCEEDING);
        dbExecutor.addTbUser(update);

        String text = String.format(MessageTemplates.startCommandMessage,
                update.getMessage().getFrom().getFirstName());
        sendText(bot, chatId, text);

        String command = Commands.SETTINGS.getEnumCommandsDescription();
        getCommand(command).commandExecute(bot, update);
    }
}
