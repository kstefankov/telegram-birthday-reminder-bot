package com.steffs.spring.springboot.birthday_reminder_bot.executor;

import com.steffs.spring.springboot.birthday_reminder_bot.Bot;
import com.steffs.spring.springboot.birthday_reminder_bot.entities.TbUser;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.CommonSendMessagesMethods;
import com.steffs.spring.springboot.birthday_reminder_bot.service_commands.MessageTemplates;
import jakarta.annotation.PreDestroy;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

//main service - calculates period to birthday, creates scheduled notifications

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationScheduler implements CommonSendMessagesMethods {
    final String DAY = "day";
    final String HOUR = "hour";
    final String MINUTE = "minute";

    @Value("${notification.max-delay-seconds}")
    int MAX_DELAY_SECONDS; //notifications will be randomly distributed within this time period
    @Value("${notification.shutdown-timeout-seconds}")
    int SHUTDOWN_TIMEOUT_SECONDS; //the period to execute by thread all tasks left, on expiration thread will ve shut down

    final DBExecutor dbExecutor;
    final Bot bot;
    final ScheduledExecutorService executor;

    @Autowired
    public NotificationScheduler(Bot bot) {
        this.bot = bot;
        this.dbExecutor = bot.getDbExecutor();
        this.executor = Executors.newScheduledThreadPool(
                Runtime.getRuntime().availableProcessors(),
                new NotificationThreadFactory()
        );
    }

    //Spring Scheduler initiates the process every morning at this time
    @Scheduled(cron = "${notification.cron}")
    public void createNotification() {
        List<TbUser> usersToNotify = dbExecutor.getTbUsersForNotification();
        log.info(MessageTemplates.logNumberOfUsersForNotificationFound, usersToNotify.size());
        if (usersToNotify.isEmpty()) return;

        // distribute notifications with random delay
        for (TbUser tbUser : usersToNotify) {
            executor.schedule(() ->
                            sendNotification(tbUser),
                    ThreadLocalRandom.current().nextInt(MAX_DELAY_SECONDS), TimeUnit.SECONDS
            );
        }
    }

    private void sendNotification(TbUser tbUser) {
        Timestamp birthdayDate = tbUser.getBirthday();
        LocalDate calculatedNextBirthday = calculateNextBirthday(birthdayDate);
        String stringCalculatedNextBirthday = calculatedNextBirthday.format(dateTimeFormatter);

        //days, approximate hours and minutes to birthday
        long daysToBirthday = ChronoUnit.DAYS.between(LocalDate.now(), calculatedNextBirthday);
        long hoursToBirthday = daysToBirthday * 24;
        long minutesToBirthday = hoursToBirthday * 60;

        String message;
        String pictureName;

        //notification re how many days, hours, minutes left to birthday
        if (daysToBirthday != 0) {
            message = String.format(MessageTemplates.nextBirthdayNotification,
                    tbUser.getName(),
                    stringCalculatedNextBirthday,
                    daysToBirthday,
                    declensionOfNumbers(daysToBirthday, DAY),
                    hoursToBirthday,
                    declensionOfNumbers(hoursToBirthday, HOUR),
                    minutesToBirthday,
                    declensionOfNumbers(minutesToBirthday, MINUTE)
            );
            pictureName = "daily_reminder_pic";
        }
        // birthday congratulation
        else {
            message = String.format(MessageTemplates.birthdayCongratulation,
                    tbUser.getName(),
                    stringCalculatedNextBirthday
            );
            pictureName = "congratulations_pic";
        }
        sendPhotoWithMessage(bot, tbUser.getChatId(), pictureName, message);
    }

    //makes declension of a day, hour, minute in accordance with Russian language rules
    public String declensionOfNumbers(long number, String type) {
        long lastDigit = number % 10;
        String result = "none";
        switch (type) {
            case (DAY) -> {
                if (number >= 11 && number <= 19) result = "дней";
                else if (lastDigit == 1) result = "день";
                else if (lastDigit >= 2 && lastDigit <= 4) result = "дня";
                else result = "дней";
            }
            case (HOUR) -> {
                if (number >= 11 && number <= 19) result = "часов";
                else if (lastDigit == 1) result = "час";
                else if (lastDigit >= 2 && lastDigit <= 4) result = "часа";
                else result = "часов";
            }
            case (MINUTE) -> {
                if (number >= 11 && number <= 19) result = "минут";
                else if (lastDigit == 1) result = "минута";
                else if (lastDigit >= 2 && lastDigit <= 4) result = "минуты";
                else result = "минут";
            }
        }
        return result;
    }

    //calculation of the next birthday
    public LocalDate calculateNextBirthday(Timestamp birthdayDate) {
        LocalDate localDateBirthDate = birthdayDate.toLocalDateTime().toLocalDate();
        int birthDay = localDateBirthDate.getDayOfMonth();
        Month birthMonth = localDateBirthDate.getMonth();

        //leap years are to be beared in mind
        LocalDate today = LocalDate.now();
        LocalDate nextBirthday = LocalDate.of(today.getYear(), birthMonth, 1); //creates a date of current year, month = month of birth, day = 1 (every month has 1st day), e.g. 2025-02-01

        //correction for a leap year, if needed
        int adjustedDay = (birthMonth == Month.FEBRUARY && birthDay > 28)
                ? nextBirthday.with(MonthDay.of(birthMonth, 28)).lengthOfMonth()
                : birthDay;
        nextBirthday = nextBirthday.withDayOfMonth(adjustedDay);

        //if birthday in current year is passed then the year of birthday is to be corrected
        if (nextBirthday.isBefore(today)) {
            nextBirthday = LocalDate.of(today.getYear() + 1, birthMonth, 1);

            adjustedDay = (birthMonth == Month.FEBRUARY && birthDay > 28)
                    ? nextBirthday.with(MonthDay.of(birthMonth, 28)).lengthOfMonth()
                    : birthDay;
            nextBirthday = nextBirthday.withDayOfMonth(adjustedDay);
        }
        return nextBirthday;
    }

    // Custom thread factory
    private static class NotificationThreadFactory implements ThreadFactory {
        private final AtomicInteger counter = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r, "notification-worker-" + counter.getAndIncrement());
            thread.setPriority(Thread.MIN_PRIORITY);
            thread.setUncaughtExceptionHandler((t, e) ->
                    log.error("Uncaught exception in thread {}: {}", t.getName(), e.getMessage()));
            return thread;
        }
    }

    // Graceful shutdown
    @PreDestroy
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                List<Runnable> tryRunnableList = executor.shutdownNow();
                log.info(tryRunnableList.size() + " tasks were terminated in try block");
            }
        } catch (InterruptedException e) {
            List<Runnable> catchRunnableList = executor.shutdownNow();
            log.info(catchRunnableList.size() + " tasks were terminated in catch block");
            Thread.currentThread().interrupt();
        }
    }
}
