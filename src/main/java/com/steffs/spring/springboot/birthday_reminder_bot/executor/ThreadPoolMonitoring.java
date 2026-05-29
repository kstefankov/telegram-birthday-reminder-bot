package com.steffs.spring.springboot.birthday_reminder_bot.executor;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.CommonSendMessagesMethods;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.MessageTemplates;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadPoolExecutor;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ThreadPoolMonitoring implements CommonSendMessagesMethods {

    final ThreadPoolTaskExecutor botTaskExecutor;
    final Bot bot;

    @Value("${owner.id}")
    Long ownerId;

    long previousCompletedTaskCount = 0L;
    long previousTotalTaskCount = 0L;

    public ThreadPoolMonitoring(@Autowired Bot bot,
                                @Qualifier("telegramTaskExecutor") ThreadPoolTaskExecutor botTaskExecutor) {
        this.bot = bot;
        this.botTaskExecutor = botTaskExecutor;
    }

    @Scheduled(cron = "${notification.cron}")
    public void printThreadPoolStatus() {
        ThreadPoolExecutor executor = (ThreadPoolExecutor) botTaskExecutor.getThreadPoolExecutor();
        long currentCompletedTaskCount = executor.getCompletedTaskCount() - previousCompletedTaskCount;
        previousCompletedTaskCount = executor.getCompletedTaskCount();
        long currentTotalTaskCount = executor.getTaskCount() - previousTotalTaskCount;
        previousTotalTaskCount = executor.getTaskCount();

        String text = String.format(MessageTemplates.serviceThreadPoolInfo,
                executor.getActiveCount(),
                executor.getPoolSize(),
                executor.getCorePoolSize(),
                executor.getMaximumPoolSize(),
                executor.getQueue().size(),
                currentCompletedTaskCount,
                currentTotalTaskCount
                );
        sendTextFromUser(bot, ownerId, text);
    }
}
