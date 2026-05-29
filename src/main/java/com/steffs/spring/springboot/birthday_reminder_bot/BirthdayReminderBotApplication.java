package com.steffs.spring.springboot.birthday_reminder_bot;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Slf4j
public class BirthdayReminderBotApplication {

    public static void main(String[] args) {
        SpringApplication.run(BirthdayReminderBotApplication.class, args);

        log.info("BirthdayReminderBotApplication started");
    }

}
