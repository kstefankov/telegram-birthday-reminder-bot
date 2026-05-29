package com.steffs.spring.springboot.birthday_reminder_bot.enums;

import lombok.Getter;

@Getter
public enum ButtonsTemplates {
    FORWARD (">>"),
    BACKWARD ("<<"),
    IGNORE ("IGNORE"),
    SPACE (" ");

    private final String template;
    ButtonsTemplates(String template) {
        this.template = template;
    }
}
