package com.steffs.spring.springboot.birthday_reminder_bot;

import com.steffs.spring.springboot.birthday_reminder_bot.entities.TbUser;
import com.steffs.spring.springboot.birthday_reminder_bot.enums.TbUserStates;
import com.steffs.spring.springboot.birthday_reminder_bot.executor.DBExecutor;
import com.steffs.spring.springboot.birthday_reminder_bot.handlers.ActionHandler;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.CommandsList;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.MessageTemplates;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.concurrent.ConcurrentHashMap;


@Component
@Slf4j
public class Bot extends TelegramLongPollingBot {

    @Value("${bot.name}")
    String botName;

    @Value("${owner.id}")
    Long chatId;

    @Getter
    ConcurrentHashMap<Long, TbUserStates> tbUserStatesMap;

    @Autowired
    @Getter
    DBExecutor dbExecutor;

    @Autowired
    ActionHandler actionHandler;

    static DefaultBotOptions defaultBotOptions;

    static {
        defaultBotOptions = new DefaultBotOptions();
        defaultBotOptions.setGetUpdatesTimeout(60); // for how long updates are to be waited
    }

    public Bot(@Value("${bot.token}") String botToken) {
        super(defaultBotOptions, botToken);
//        super(botToken);
        tbUserStatesMap = new ConcurrentHashMap<>();
        try {
            //Main menu creation
            execute(new SetMyCommands(CommandsList.listOfCommands,
                    new BotCommandScopeDefault(), null));
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logMainMenuCreation, e.getMessage());
        }
        log.info(MessageTemplates.logBotConstructor);
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.getMyChatMember() != null) {
            TbUser tbUser = dbExecutor.getTbUserByChatId(update.getMyChatMember().getChat().getId());
            if (update.getMyChatMember().getNewChatMember().getStatus().equals("kicked")) {
                tbUser.setReminderState(false);
                dbExecutor.saveChanges(tbUser);
            } else {
                tbUser.setReminderState(true);
                dbExecutor.saveChanges(tbUser);
            }
            return;
        }
        try {
            actionHandler.handle(this, update);
        } catch (Exception e) {
            log.error(MessageTemplates.logUpdateHandlingError, e);
        }
    }

    @Override
    public String getBotUsername() {
        return botName;
    }
}
