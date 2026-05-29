package com.steffs.spring.springboot.birthday_reminder_bot.handlers;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import com.steffs.spring.springboot.birthday_reminder_bot.enums.ButtonsTemplates;
import com.steffs.spring.springboot.birthday_reminder_bot.enums.Commands;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.CommandsList;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.CommonSendMessagesMethods;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;

//distribute callbacks between methods
@Component
public class CallBackHandler implements CommandsList, CommonSendMessagesMethods {

    public void handleCallBackQuery(Bot bot, Update update){
        CallbackQuery callbackQuery = update.getCallbackQuery();
        String callData = callbackQuery.getData();

        if (callData.startsWith("settings_")) {
            String command = Commands.SETTINGS.getEnumCommandsDescription();
            getCommand(command).callBackExecute(bot, update);
        }

        if (callData.startsWith("YY_") || callData.startsWith("YEAR_") || callData.startsWith("MONTH_")
                || callData.startsWith("DAY_")) {
            String command = Commands.SETTINGS.getEnumCommandsDescription();
            getCommand(command).callBackExecute(bot, update);
        }

        if(callData.equals(ButtonsTemplates.IGNORE.getTemplate())){
            closeAnswerCallbackQuery(bot, update);
        }
    }
}
