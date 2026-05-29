package com.steffs.spring.springboot.birthday_reminder_bot.service_commands;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import com.steffs.spring.springboot.birthday_reminder_bot.enums.TbUserStates;
import com.steffs.spring.springboot.birthday_reminder_bot.executor.DBExecutor;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FeedBackCommand implements Command, CommonSendMessagesMethods {

    @Value("${owner.id}")
    Long ownerId;

    @Override
    public void commandExecute(Bot bot, Update update) {
        Long chatId = update.getMessage().getChatId();
        if(bot.getTbUserStatesMap().replace(chatId, TbUserStates.FEEDBACK) == null){
            bot.getTbUserStatesMap().put(chatId, TbUserStates.FEEDBACK);
        }
        sendText(bot, chatId, MessageTemplates.feedbackMessage);
    }

    public void execute(Bot bot, Update update) {
        Long chatId = update.getMessage().getChatId();
        String feedback = update.getMessage().getText();
        Integer feedbackId = update.getMessage().getMessageId();
        DBExecutor dbExecutor = bot.getDbExecutor();
        Long tbUserDBId = dbExecutor.getTbUserByChatId(chatId).getId();

        String feedBackInfo = String.format(MessageTemplates.feedBackInfo,
                tbUserDBId,
                chatId,
                feedback,
                feedbackId);

        sendTextFromUser(bot, ownerId, feedBackInfo); //sends a notification to the bot owner
        log.info(MessageTemplates.logSentToAdminFeedbackMessage, feedBackInfo);

        sendTextWithQuotation(bot, update, MessageTemplates.replyToFeedback);
        bot.getTbUserStatesMap().replace(chatId, TbUserStates.PROCEEDING);
    }
}
