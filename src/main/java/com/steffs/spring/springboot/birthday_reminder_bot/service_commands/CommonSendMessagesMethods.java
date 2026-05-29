package com.steffs.spring.springboot.birthday_reminder_bot.service_commands;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public interface CommonSendMessagesMethods {
    Logger log = LoggerFactory.getLogger(Class.class);
    DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy",
            new Locale("ru"));

    //To send plain text message
    default void sendText(Bot absSender, Long chatId, String message) {
        SendMessage sendMessage = SendMessage.builder().text(message).chatId(chatId)
                .parseMode(ParseMode.MARKDOWNV2).build();
        try {
            absSender.execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logInfoMessageException,
                    this.getClass(), e.getMessage());
        }
    }

    //To send plain text message without parseMode
    default void sendTextFromUser(Bot absSender, Long chatId, String message) {
        SendMessage sendMessage = SendMessage.builder().text(message).chatId(chatId).build();
        try {
            absSender.execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logInfoMessageException,
                    this.getClass(), e.getMessage());
        }
    }

    //to send text message with markup
    default void sendTextWithMarkup(Bot bot, Update update, String message
            , InlineKeyboardMarkup inlineKeyboardMarkup) {

        SendMessage sendMessage = SendMessage.builder()
                .chatId(update.getMessage().getChatId()).text(message).build();
        sendMessage.setParseMode(ParseMode.MARKDOWNV2);
        sendMessage.setReplyMarkup(inlineKeyboardMarkup);

        try {
            bot.execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logInfoMessageException,
                    this.getClass(), e.getMessage());
        }
    }

    //to amend sent text message with markup
    default void editTextWithMarkup(Bot bot, Update update, String message
            , InlineKeyboardMarkup inlineKeyboardMarkup) {

        EditMessageText updatedText = EditMessageText.builder()
                .chatId(update.getCallbackQuery().getMessage().getChatId())
                .messageId(update.getCallbackQuery().getMessage().getMessageId()).text(message).build();
        updatedText.setParseMode(ParseMode.MARKDOWNV2);
        updatedText.setReplyMarkup(inlineKeyboardMarkup);

        closeAnswerCallbackQuery(bot, update);

        try {
            bot.execute(updatedText);
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logInfoCallBackMessageException,
                    this.getClass(), update.getCallbackQuery().getData(), e.getMessage());
        }
    }

    //to amend only markup
    default void editMarkup(Bot bot, Update update, InlineKeyboardMarkup inlineKeyboardMarkup) {

        EditMessageReplyMarkup newMarkup = EditMessageReplyMarkup.builder()
                .chatId(update.getCallbackQuery().getMessage().getChatId())
                .messageId(update.getCallbackQuery().getMessage().getMessageId()).build();
        newMarkup.setReplyMarkup(inlineKeyboardMarkup);

        closeAnswerCallbackQuery(bot, update);

        try {
            bot.execute(newMarkup);
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logInfoCallBackMessageException,
                    this.getClass(), update.getCallbackQuery().getData(), e.getMessage());
        }
    }

    //to send text message with quotation
    default void sendTextWithQuotation(Bot bot, Update update, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(update.getMessage().getChatId())
                .text(text)
                .replyToMessageId(update.getMessage().getMessageId())
                .build();

        try {
            bot.execute(message);
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logInfoMessageException,
                    this.getClass(), e.getMessage());
        }
    }

    //to delete message
    default void deleteMessage(Bot bot, Update update) {
        DeleteMessage deleteMessage = DeleteMessage.builder()
                .chatId(update.getCallbackQuery().getMessage().getChatId())
                .messageId(update.getCallbackQuery().getMessage().getMessageId()).build();

        closeAnswerCallbackQuery(bot, update);

        try {
            bot.execute(deleteMessage);
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logInfoCallBackMessageException,
                    this.getClass(), update.getCallbackQuery().getData(), e.getMessage());
        }
    }

    //to close callback
    default void closeAnswerCallbackQuery(Bot bot, Update update) {
        AnswerCallbackQuery close = AnswerCallbackQuery.builder()
                .callbackQueryId(update.getCallbackQuery().getId()).build();

        try {
            bot.execute(close);
        } catch (TelegramApiException e) {
            log.error(MessageTemplates.logInfoCallBackMessageException,
                    this.getClass(), update.getCallbackQuery().getData(), e.getMessage());
        }
    }

    //to send photo with text
    default void sendPhotoWithMessage(Bot bot, Long chatId, String pictureName, String message) {

        Resource resource = new ClassPathResource("pictures/" + pictureName + ".jpg");
        try(InputStream inputStream = resource.getInputStream()){
            InputFile inputFile = new InputFile(inputStream, pictureName);
            SendPhoto sendPhoto = SendPhoto.builder()
                    .chatId(chatId)
                    .photo(inputFile)
                    .caption(message)
                    .parseMode(ParseMode.MARKDOWNV2)
                    .build();
            try {
                bot.execute(sendPhoto);
            } catch (TelegramApiException e) {
                log.error(MessageTemplates.logInfoSendPhotoException,
                        this.getClass(), e.getMessage());
            }
        } catch (IOException e){
            log.error(MessageTemplates.logLoadPictureException, pictureName, e.getMessage());
        }
    }
}
