package com.steffs.spring.springboot.birthday_reminder_bot;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.time.Duration;

@Configuration
@EnableScheduling
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)

public class BotConfig {
    @Value("${bot.name}")
    String botName;

    @Value("${bot.token}")
    String botToken;

    @Value("${spring.task.execution.pool.core-size}")
    int corePoolSize;

    @Value("${spring.task.execution.pool.max-size}")
    int maxPoolSize;

    @Value("${spring.task.execution.pool.queue-capacity}")
    int queueCapacity;

    @Value("${spring.task.execution.pool.keep-alive}")
    Duration keepAlive;

    @Value("${spring.task.execution.thread-name-prefix}")
    String threadNamePrefix;

    @Bean
    public TelegramBotsApi init(Bot bot) throws TelegramApiException {
        var telegramBot = new TelegramBotsApi(DefaultBotSession.class);
        telegramBot.registerBot(bot);
        return telegramBot;
    }

    @Bean(name = "telegramTaskExecutor")
    public ThreadPoolTaskExecutor botTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.initialize();
        return executor;
    }
}
