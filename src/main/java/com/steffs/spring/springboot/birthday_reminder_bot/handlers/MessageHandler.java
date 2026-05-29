package com.steffs.spring.springboot.birthday_reminder_bot.handlers;


import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import com.steffs.spring.springboot.birthday_reminder_bot.enums.TbUserStates;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.CommandsList;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.FeedBackCommand;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.UnknownCommand;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

//distribute messages between methods
@Component
public class MessageHandler implements CommandsList {

    @Autowired
    FeedBackCommand feedBackCommand;

    @Autowired
    UnknownCommand unknownCommand;

    public void handleMessage(Bot bot, Update update) {
        String message = update.getMessage().getText().trim();

        final String COMMAND_PREFIX = "/";

        //distinguishing of commands
        if (message.startsWith(COMMAND_PREFIX)) {
            String command = message.split(" ")[0].toLowerCase();
            getCommand(command).commandExecute(bot, update);
        }
        else if (bot.getTbUserStatesMap().get(update.getMessage().getChatId()) == TbUserStates.FEEDBACK) {
            feedBackCommand.execute(bot, update);
        }
        else {
            unknownCommand.commandExecute(bot, update);
        }
    }
}
