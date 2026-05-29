package com.steffs.spring.springboot.birthday_reminder_bot.service_commands;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import org.telegram.telegrambots.meta.api.objects.Update;

public interface Command {

    default void commandExecute(Bot bot, Update update){};

    default void callBackExecute(Bot bot, Update update){};


}
