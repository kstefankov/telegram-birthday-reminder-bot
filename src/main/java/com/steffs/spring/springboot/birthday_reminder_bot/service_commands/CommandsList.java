package com.steffs.spring.springboot.birthday_reminder_bot.service_commands;

import com.steffs.spring.springboot.birthday_reminder_bot.enums.Commands;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;

import java.util.List;
import java.util.Map;

public interface CommandsList {

        //to build main menu
        Command unknownCommand = new UnknownCommand();
        List<BotCommand> listOfCommands = List.of(
                new BotCommand(Commands.START.getEnumCommandsDescription(), "запуск бота"),
                new BotCommand(Commands.SETTINGS.getEnumCommandsDescription(), "мои настройки"),
                new BotCommand(Commands.FEEDBACK.getEnumCommandsDescription(), "обратная связь"),
                new BotCommand(Commands.OTHER_BOTS.getEnumCommandsDescription(), "другие наши боты"),
                new BotCommand(Commands.HELP.getEnumCommandsDescription(), "как тут что работает")
        );

        //to switch between commands in MessageHandler without additional coding
        Map<String, Command> commandsContainer = Map.of(
                Commands.START.getEnumCommandsDescription(), new StartCommand(),
                Commands.SETTINGS.getEnumCommandsDescription(), new SettingsCommand(),
                Commands.FEEDBACK.getEnumCommandsDescription(), new FeedBackCommand(),
                Commands.OTHER_BOTS.getEnumCommandsDescription(), new OtherBotsCommand(),
                Commands.HELP.getEnumCommandsDescription(), new HelpCommand()
        );

        default Command getCommand(String key) {
                return commandsContainer.getOrDefault(key, unknownCommand);
        }

}
