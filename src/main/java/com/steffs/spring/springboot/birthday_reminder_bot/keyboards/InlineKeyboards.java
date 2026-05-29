package com.steffs.spring.springboot.birthday_reminder_bot.keyboards;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InlineKeyboards {

    //to build a markup that consists of 2 buttons
    public InlineKeyboardMarkup twoButtonsInlineKeyboardMarkup(String label1, String callBackData1,
                                                               String label2, String callBackData2) {

        InlineKeyboardButton btn1 = InlineKeyboardButton.builder()
                .text(label1)
                .callbackData(callBackData1).build();

        InlineKeyboardButton btn2 = InlineKeyboardButton.builder()
                .text(label2)
                .callbackData(callBackData2)
                .build();

        return InlineKeyboardMarkup.builder()
                .keyboardRow(List.of(btn1, btn2))
                .build();
    }

    //markup factory to build a markup that consists of N buttons with a number of buttons per row constraint
    public InlineKeyboardMarkup inlineKeyboardMarkupFactory(@Min(1) @Max(4) int buttonsPerRow,
                                                            String... buttons) {

        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        List<InlineKeyboardButton> buttonsArrayList = new ArrayList<>();

        for (int i = 0; i < buttons.length; i += 2) {
            String label = buttons[i];
            String callBackData = buttons[i + 1];

            InlineKeyboardButton btn = new InlineKeyboardButton(label);
            btn.setCallbackData(callBackData);
            buttonsArrayList.add(btn);
        }

        if (buttonsPerRow == buttonsArrayList.size()) {
            rows.add(buttonsArrayList);
        } else {
            int i = 0;
            while (i < buttonsArrayList.size()) {
                int endIndex = i + buttonsPerRow;
                endIndex = Math.min(endIndex, buttonsArrayList.size());
                rows.add(buttonsArrayList.subList(i, endIndex));
                i = endIndex;
            }
        }
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }
}
