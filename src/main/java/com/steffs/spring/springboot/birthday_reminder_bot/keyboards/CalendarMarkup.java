package com.steffs.spring.springboot.birthday_reminder_bot.keyboards;

import com.steffs.spring.springboot.birthday_reminder_bot.enums.Months;
import com.steffs.spring.springboot.birthday_reminder_bot.enums.ButtonsTemplates;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

//builds calendar view
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CalendarMarkup {
    int numberOfRows = 5;
    int buttonsPerRow = 4;

    int endYear = Year.now().getValue();

    //view of list of years
    public InlineKeyboardMarkup yearSelectionKeyboard(Update update) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        List<InlineKeyboardButton> navigationButtons = new ArrayList<>();

        InlineKeyboardButton backwardButton = InlineKeyboardButton.builder()
                .text(ButtonsTemplates.BACKWARD.getTemplate()).callbackData("YY_" + ButtonsTemplates.BACKWARD.getTemplate()).build();
        InlineKeyboardButton forwardButton = InlineKeyboardButton.builder()
                .text(ButtonsTemplates.FORWARD.getTemplate()).callbackData("YY_" + ButtonsTemplates.FORWARD.getTemplate()).build();
        navigationButtons.add(backwardButton);

        //switching between views of lists of years
        if (update.hasCallbackQuery()) {
            String callData = update.getCallbackQuery().getData();
            if (callData.substring(3).equals(ButtonsTemplates.BACKWARD.getTemplate())) {
                endYear -= (numberOfRows * buttonsPerRow);
            } else if (callData.substring(3).equals(ButtonsTemplates.FORWARD.getTemplate())) {
                endYear += (numberOfRows * buttonsPerRow);
            }
            if (endYear < (Year.now().getValue()-numberOfRows * buttonsPerRow + 1)) {
                navigationButtons.add(forwardButton);
            }
        }

        int startYear = endYear - (numberOfRows * buttonsPerRow) + 1;

        //Builds the view of years
        while (startYear <= endYear) {
            int endRange = Math.min(startYear + buttonsPerRow, endYear);
            List<Integer> buttonsDataList = IntStream.rangeClosed(startYear, endRange).boxed().toList(); //list of years to build the view
            List<InlineKeyboardButton> buttonsArrayList = buttonsDataList.stream().map(el -> {
                InlineKeyboardButton button = new InlineKeyboardButton(String.valueOf(el));
                button.setCallbackData("YEAR_" + String.valueOf(el));
                return button;
            }).toList(); // creates buttons from the list of figures
            rows.add(buttonsArrayList);
            startYear = endRange + 1;
        }

        rows.add(navigationButtons);

        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    //view of list of months
    public InlineKeyboardMarkup monthKeyboard(Update update) {
        int buttonsPerRow = 3;
        String callData = ButtonsTemplates.IGNORE.getTemplate();

        if (update.hasCallbackQuery()) {
            callData = update.getCallbackQuery().getData();
            callData = callData.substring(callData.indexOf("_") + 1);
        }

        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        String finalCallData = callData;
        List<InlineKeyboardButton> buttonArrayList = Months.stream().map(el -> {
            InlineKeyboardButton button = new InlineKeyboardButton(el.getMonthName());
            button.setCallbackData("MONTH_" + finalCallData + "-" + el);

            return button;
        }).toList(); // creates buttons from the list of months from enum

        int i = 0;
        // builds rows of months from the list of months
        while (i < buttonArrayList.size()) {
            int endIndex = i + buttonsPerRow;
            endIndex = Math.min(endIndex, buttonArrayList.size());
            rows.add(buttonArrayList.subList(i, endIndex));
            i = endIndex;
        }

        List<InlineKeyboardButton> yearButtonList = List.of(InlineKeyboardButton.builder().text(callData)
                .callbackData(ButtonsTemplates.IGNORE.getTemplate()).build());
        rows.add(yearButtonList);

        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    //view of list of days of the chosen month
    public InlineKeyboardMarkup dayKeyboard(Update update) {

        int buttonsPerRow = 7;
        String callData;
        String yearData;
        String monthData;
        String[] daysOfWeek = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"}; // names of days of a week

        if (update.hasCallbackQuery()) {
            callData = update.getCallbackQuery().getData();
            yearData = callData.substring(callData.indexOf("_") + 1, callData.indexOf("-"));
            monthData = callData.substring(callData.indexOf("-") + 1);
        } else {
            monthData = "none";
            yearData = "none";
        }
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        Month month = Month.valueOf(monthData);

        List<InlineKeyboardButton> daysOfWeekList = Arrays.stream(daysOfWeek).map(el -> {
            InlineKeyboardButton button = new InlineKeyboardButton(el);
            button.setCallbackData(ButtonsTemplates.IGNORE.getTemplate());
            return button;
        }).toList(); //creates list of buttons with names of days of a week
        rows.add(daysOfWeekList);

        int startDate = 1;
        int endDate = month.length(Year.parse(yearData).isLeap()); //leap year is to be beared in mind
        int weekDaysCounter = LocalDate.of(Integer.parseInt(yearData), month, 1)
                .getDayOfWeek().getValue() - 1; //determines the ordinal number of the 1st day of the month
        List<InlineKeyboardButton> buttonsArrayList = Stream.concat(Stream.generate(() -> {
                    InlineKeyboardButton button = new InlineKeyboardButton(ButtonsTemplates.SPACE.getTemplate());
                    button.setCallbackData(ButtonsTemplates.IGNORE.getTemplate());
                    return button;
                }).limit(weekDaysCounter), //adds empty buttons before the 1st day if it is not Monday to the list of buttons
                IntStream.rangeClosed(startDate, endDate).boxed().map(el -> {
                    InlineKeyboardButton button = new InlineKeyboardButton(String.valueOf(el));
                    button.setCallbackData("DAY_" + yearData + "-" + month.getValue() + "-" + el);
                    return button;
                })).collect(Collectors.toList()); //adds days buttons to the list of buttons

        //number of rows ranges from 4 to 6 and depends on the number of empty sells
        // before the first day of the month and the number of days in the month
        int ordinaryNumberOfRows = (int)Math.ceil((double)endDate/7);
        int ordinaryMonthTemplate = (buttonsPerRow * ordinaryNumberOfRows);
        int numberOfRows = (weekDaysCounter + endDate) > ordinaryMonthTemplate ?
                (ordinaryNumberOfRows + (int)Math.ceil((double)((weekDaysCounter + endDate) - ordinaryMonthTemplate)/7))
                : ordinaryNumberOfRows;

        int numberOfEmptyFieldsEnd = (numberOfRows * buttonsPerRow) % buttonsArrayList.size();
        List<InlineKeyboardButton> afterSpace = Stream.generate(() -> {
            InlineKeyboardButton button = new InlineKeyboardButton(ButtonsTemplates.SPACE.getTemplate());
            button.setCallbackData(ButtonsTemplates.IGNORE.getTemplate());
            return button;
        }).limit(numberOfEmptyFieldsEnd).toList(); //adds empty buttons after the last day of the month is it is not Sunday

        buttonsArrayList.addAll(afterSpace);

        // builds rows of days from the list of days and empty fields
        int i = 0;
        while (i < buttonsArrayList.size()) {
            int endIndex = i + buttonsPerRow;
            endIndex = Math.min(endIndex, buttonsArrayList.size());
            rows.add(buttonsArrayList.subList(i, endIndex));
            i = endIndex;
        }

        List<InlineKeyboardButton> monthButtonList = List.of(InlineKeyboardButton.builder()
                .text(Months.valueOf(monthData).getMonthName())
                .callbackData(ButtonsTemplates.IGNORE.getTemplate()).build());
        List<InlineKeyboardButton> yearButtonList = List.of(InlineKeyboardButton.builder().text(yearData)
                .callbackData(ButtonsTemplates.IGNORE.getTemplate()).build());
        rows.add(monthButtonList);
        rows.add(yearButtonList);

        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

}
