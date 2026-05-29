package com.steffs.spring.springboot.birthday_reminder_bot.repository;


import com.steffs.spring.springboot.birthday_reminder_bot.entities.TbUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BirthdayReminderRepository extends JpaRepository<TbUser, Long> {
    Optional<TbUser> findTbUserByChatId(Long chatId);

}
