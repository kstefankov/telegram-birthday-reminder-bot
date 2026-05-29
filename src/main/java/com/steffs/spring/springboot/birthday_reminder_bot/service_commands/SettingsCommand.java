package com.steffs.spring.springboot.birthday_reminder_bot.service_commands;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import com.steffs.spring.springboot.birthday_reminder_bot.entities.TbUser;
import com.steffs.spring.springboot.birthday_reminder_bot.executor.DBExecutor;
import com.steffs.spring.springboot.birthday_reminder_bot.keyboards.CalendarMarkup;
import com.steffs.spring.springboot.birthday_reminder_bot.keyboards.InlineKeyboards;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SettingsCommand implements Command, CommonSendMessagesMethods {
    final InlineKeyboards inlineKeyboards;
    final CalendarMarkup calendarMarkup;

    public SettingsCommand() {
        this.inlineKeyboards = new InlineKeyboards();
        this.calendarMarkup = new CalendarMarkup();
    }

    @Override
    public void commandExecute(Bot bot, Update update) {
        DBExecutor dbExecutor = bot.getDbExecutor();
        TbUser tbUser = dbExecutor.getTbUserByChatId(update.getMessage().getChatId());
        Timestamp birthday = tbUser.getBirthday();
        InlineKeyboardMarkup inlineKeyboardMarkup;

        String text;
        if (birthday != null) {

            text = String.format(MessageTemplates.mainSettingsMessage,
                    dateTimeFormatter.format(birthday.toLocalDateTime()));

            String label2 = tbUser.getReminderState() ? MessageTemplates.switchNotificationsOff
                    : MessageTemplates.switchNotificationsOn;

            inlineKeyboardMarkup = inlineKeyboards.inlineKeyboardMarkupFactory
                    (2, "Изменить дату рождения", "settings_change_birthday_date",
                            label2, "settings_subscription", "Отменить", "settings_not_willing_to_change");
        } else {
            text = MessageTemplates.yearSelection;
            inlineKeyboardMarkup = calendarMarkup.yearSelectionKeyboard(update);
        }
        sendTextWithMarkup(bot, update, text, inlineKeyboardMarkup);
    }

    @Override
    public void callBackExecute(Bot bot, Update update) {
        InlineKeyboardMarkup inlineKeyboardMarkup;
        String callData = update.getCallbackQuery().getData();

        if (callData.equals("settings_change_birthday_date")) {
            inlineKeyboardMarkup = calendarMarkup.yearSelectionKeyboard(update);
            editTextWithMarkup(bot, update, MessageTemplates.yearSelection, inlineKeyboardMarkup);
        }

        if (callData.startsWith("YY_")) {
            inlineKeyboardMarkup = calendarMarkup.yearSelectionKeyboard(update);
            editMarkup(bot, update, inlineKeyboardMarkup);
        }

        if (callData.startsWith("YEAR_")) {
            inlineKeyboardMarkup = calendarMarkup.monthKeyboard(update);
            editTextWithMarkup(bot, update, MessageTemplates.monthSelection, inlineKeyboardMarkup);
        }

        if (callData.startsWith("MONTH_")) {
            inlineKeyboardMarkup = calendarMarkup.dayKeyboard(update);
            editTextWithMarkup(bot, update, MessageTemplates.daySelection, inlineKeyboardMarkup);
        }

        if (callData.startsWith("DAY_")) {
            String fullCallData = update.getCallbackQuery().getData();
            LocalDate birthdayAsLocalDate = LocalDate.parse(fullCallData.substring
                            (fullCallData.indexOf("_") + 1), DateTimeFormatter.ofPattern("yyyy-M-d"));
            LocalDate now = LocalDate.now();
            String birthdayAsString = dateTimeFormatter.format(birthdayAsLocalDate);

            //to avoid obvious user mistake - system will not allow to set current or future date
            if (birthdayAsLocalDate.isAfter(now) || birthdayAsLocalDate.isEqual(now)) {
                inlineKeyboardMarkup = inlineKeyboards.inlineKeyboardMarkupFactory
                        (1,"Ой, да, сейчас поправлю"
                                , "settings_change_birthday_date");
                String text = String.format(MessageTemplates.invalidValueWarningMessage,
                        dateTimeFormatter.format(now),
                        dateTimeFormatter.format(birthdayAsLocalDate)
                        );
                editTextWithMarkup(bot, update, text, inlineKeyboardMarkup);
                return;
            }
            String text = String.format(MessageTemplates.chosenDateConfirmation, birthdayAsString);
            inlineKeyboardMarkup = inlineKeyboards.twoButtonsInlineKeyboardMarkup
                    ("Да, сохранить", "settings_save_birthday_"
                                    + fullCallData.substring(fullCallData.indexOf("_") + 1),
                            "Изменить", "settings_change_birthday_date");
            editTextWithMarkup(bot, update, text, inlineKeyboardMarkup);
        }

        if (callData.startsWith("settings_save_birthday_")){
            DBExecutor dbExecutor = bot.getDbExecutor();
            TbUser tbUser = dbExecutor.getTbUserByChatId(update.getCallbackQuery().getMessage().getChatId());
            String fullCallData = update.getCallbackQuery().getData();
            Timestamp birthdayTimestamp = Timestamp.valueOf
                    (LocalDate.parse(fullCallData.substring(fullCallData.lastIndexOf("_") + 1)
                            , DateTimeFormatter.ofPattern("yyyy-M-d")).atStartOfDay());
            tbUser.setBirthday(birthdayTimestamp);

            dbExecutor.saveChanges(tbUser);

            deleteMessage(bot, update);
            LocalDate localDateBirthdayDate = birthdayTimestamp.toLocalDateTime().toLocalDate();
            String stringBirthdayDate = localDateBirthdayDate.format(dateTimeFormatter);

            String text = String.format(MessageTemplates.onChooseMessage, stringBirthdayDate);
            sendText(bot, update.getCallbackQuery().getMessage().getChatId(), text);
        }

        //subscription switcher
        if (callData.equals("settings_subscription")){
            DBExecutor dbExecutor = bot.getDbExecutor();
            //TODO: изменить порядок получения чатИД на общий с проверкой
            TbUser tbUser = dbExecutor.getTbUserByChatId(update.getCallbackQuery().getMessage().getChatId());
            boolean changedReminderStatus = !tbUser.getReminderState();
            tbUser.setReminderState(changedReminderStatus);

            dbExecutor.saveChanges(tbUser);
            closeAnswerCallbackQuery(bot, update);

            deleteMessage(bot, update);
            String text = changedReminderStatus ? MessageTemplates.onSubscription
                    : MessageTemplates.onUnsubscription;
            sendText(bot, update.getCallbackQuery().getMessage().getChatId(), text);
        }

        if (callData.equals("settings_not_willing_to_change")) {
            deleteMessage(bot, update);
            DBExecutor dbExecutor = bot.getDbExecutor();

            Timestamp birthdayDate = dbExecutor.getBirthdayByChatId(update.getCallbackQuery().getMessage().getChatId());
            LocalDate localDateBirthdayDate = birthdayDate.toLocalDateTime().toLocalDate();
            String stringBirthdayDate = localDateBirthdayDate.format(dateTimeFormatter);

            String text = String.format(MessageTemplates.onChooseMessage, stringBirthdayDate);
            sendText(bot, update.getCallbackQuery().getMessage().getChatId(), text);
        }
    }
}


