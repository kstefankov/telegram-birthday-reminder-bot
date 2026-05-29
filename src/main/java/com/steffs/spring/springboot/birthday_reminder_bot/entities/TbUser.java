package com.steffs.spring.springboot.birthday_reminder_bot.entities;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Entity
@NoArgsConstructor
@Getter
@Setter
@FieldDefaults (level = AccessLevel.PRIVATE)
@Table(name = "birthday_tb_user")
public class TbUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long Id;

    @Column(name="name")
    String name;

    @Column(name="surname")
    String surname;

    @Column(name="nickname")
    String nickname;

    @Column(name="reg_date")
    Timestamp regDate;

    @Column(name="chat_Id")
    @NotNull
    Long chatId;

    @Column(name="birthday_date")
    Timestamp birthday;

    // users may cancel receiving notifications
    @Column(name="reminder_state", columnDefinition = "TINYINT(1)")
    Boolean reminderState;

    public TbUser(String name, String surname, String nickname, Long chatId) {
        this.name = name;
        this.surname = surname;
        this.nickname = nickname;
        this.regDate = new Timestamp(System.currentTimeMillis());
        this.chatId = chatId;
        this.reminderState = true;
    }

    @Override
    public String toString() {
        return "TbUser{" +
                "Id=" + Id +
                ", name='" + name + '\'' +
                ", surname='" + surname + '\'' +
                ", nickname='" + nickname + '\'' +
                ", regDate=" + regDate +
                ", chatId=" + chatId +
                ", birthday=" + birthday +
                ", reminderState=" + reminderState +
                '}';
    }
}
