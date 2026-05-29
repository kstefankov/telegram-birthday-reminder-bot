package com.steffs.spring.springboot.birthday_reminder_bot.executor;


import com.steffs.spring.springboot.birthday_reminder_bot.entities.TbUser;
import com.steffs.spring.springboot.birthday_reminder_bot.repository.BirthdayReminderRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Component
@Getter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public class DBExecutor {

    @Autowired
    BirthdayReminderRepository birthdayReminderRepository;

    @Autowired
    EntityManager entityManager;

    public void addTbUser(Update update) {
        Long chatId = update.getMessage().getChatId();
        User user = update.getMessage().getFrom();
        Optional<TbUser> optionalTbUser = birthdayReminderRepository.findTbUserByChatId(chatId);
        if (optionalTbUser.isEmpty()) {
            TbUser tbUser = new TbUser(
                    user.getFirstName(),
                    user.getLastName(),
                    user.getUserName(),
                    chatId
            );
            birthdayReminderRepository.save(tbUser);
            log.info("Добавлен новый пользователь с chatId {}", chatId);
        }
    }

    public TbUser getTbUserByChatId(Long chatId) {
        return birthdayReminderRepository.findTbUserByChatId(chatId).orElseThrow();
    }

    public Timestamp getBirthdayByChatId(Long chatId) {
        Optional<TbUser> optionalTbUser = birthdayReminderRepository.findTbUserByChatId(chatId);
        return optionalTbUser.map(TbUser::getBirthday).orElse(null);
    }

    public List<TbUser> getTbUsersForNotification() {
        Query query = entityManager.createQuery("from TbUser where reminderState = true and birthday is not null");
        List<TbUser> tbUsersToNotify = query.getResultList();
        return tbUsersToNotify;
    }

    public void saveChanges(TbUser tbUser) {
        birthdayReminderRepository.save(tbUser);
    }
}

