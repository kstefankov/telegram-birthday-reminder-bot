package com.steffs.spring.springboot.birthday_reminder_bot.enums;

import lombok.Getter;

import java.util.stream.Stream;

@Getter
public enum Months {
    JANUARY("Январь"),
    FEBRUARY("Февраль"),
    MARCH("Март"),
    APRIL("Апрель"),
    MAY("Май"),
    JUNE("Июнь"),
    JULY("Июль"),
    AUGUST("Август"),
    SEPTEMBER("Сентябрь"),
    OCTOBER("Октябрь"),
    NOVEMBER("Ноябрь"),
    DECEMBER("Декабрь");

    final private String monthName;

    Months(final String monthName) {
        this.monthName = monthName;
    }

    // creates a stream of Months to build a markup using stream
    public static Stream<Months> stream() {
        return Stream.of(values());
    }
}
