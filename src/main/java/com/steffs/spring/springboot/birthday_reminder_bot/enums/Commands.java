package com.steffs.spring.springboot.birthday_reminder_bot.enums;

import lombok.Getter;

@Getter
public enum Commands {
    START("/start"),
    SETTINGS("/settings"),
    FEEDBACK("/feedback"),
    OTHER_BOTS("/otherbots"),
    HELP("/help");

    private final String enumCommandsDescription;

    Commands(String enumCommandsDescription) {
        this.enumCommandsDescription = enumCommandsDescription;
    }
}
