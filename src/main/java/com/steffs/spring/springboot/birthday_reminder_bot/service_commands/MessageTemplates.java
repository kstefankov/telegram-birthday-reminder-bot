package com.steffs.spring.springboot.birthday_reminder_bot.service_commands;

public interface MessageTemplates {

    //Calendar
    String mainSettingsMessage = "Хочешь исправить дату рождения\u2753" +
            "\n\n*Текущая дата:* " +
            "*%s года*" +
            "\n\nВключить или отключить уведомления\u2753";

    String yearSelection = "Укажи дату своего рождения\\.\nДавай начнем с года \uD83D\uDC47";

    String monthSelection = "Укажи дату своего рождения\\.\nТеперь выбери месяц \uD83D\uDC47";

    String daySelection = "Укажи дату своего рождения\\.\nПоследний шаг\\.\nТеперь выбери день \uD83D\uDC47";

    String chosenDateConfirmation = "Дата твоего рождения\\:\n*%s года*\nВерно\u2753";

    String onChooseMessage = "Спасибо, что ты выбрал меня \uD83D\uDE0E" +
            "\n\nЯ буду сообщать тебе сколько дней осталось до твоего дня рождения \\(%s года\\) \uD83E\uDD73 \uD83C\uDF82 \uD83C\uDF89";

    String onUnsubscription = "Очень жаль, что ты отписался от уведомлений \uD83D\uDE2D " +
            "\nИспользуй команду /settings, чтобы снова получать уведомления \uD83D\uDCAA";

    String onSubscription = "Круто, что ты снова с нами \uD83E\uDD73";

    String switchNotificationsOff = "Отключить уведомления\uD83D\uDE2D";

    String switchNotificationsOn = "Включить уведомления\uD83D\uDE3B";


    //Notifications
    String nextBirthdayNotification = "Привет *%s* \uD83D\uDC4B" +
            "\n\nДо твоего дня рождения \\(%s года\\) осталось:" +
            "\n*%d %s* или" +
            "\nоколо *%d %s*, или" +
            "\nоколо *%d %s*" +
            "\n\uD83E\uDD73 \uD83C\uDF82 \uD83C\uDF89" +
            "\n\n*ДЕРЖИСЬ\\!\\!\\!*\uD83D\uDCAA";

    String birthdayCongratulation = "Привет *%s* \uD83D\uDC4B" +
            "\n\n*УРААААААА\\!\\!\\! С ДНЕМ РОЖДЕНЬЯ\\!\\!\\!* \uD83E\uDD73 \uD83C\uDF82 \uD83C\uDF89" +
            "\n\nСегодня %s года \\- твой особенный день\\!" +
            "\nЖелаю тебе всего самого наилучшего\\!";

    //Commands
    String invalidValueWarningMessage = "Что\\-то ты немножко напутал \ud83d\ude35\u200d\ud83d\udcab" +
            "\nДата твоего рождения должна быть раньше сегодняшнего числа \\(%s года\\)" +
            "\nА ты выбрал дату %s года \uD83E\uDD13";

    String unknownCommandWarningMessage = "Я не знаю, что мне с этим делать \uD83E\uDD74" +
            "\nПопробуй прислать то, что я смогу понять \uD83E\uDD13 или выбрать из меню \uD83D\uDCD6";

    String startCommandMessage = "Привет *%s* \uD83D\uDC4B" +
            "Хочешь каждый день знать сколько осталось до твоего дня рождения? " +
            "\uD83E\uDD73 \uD83C\uDF82 \uD83C\uDF89" +
            "\nДавай приступим\\." +
            "\nЕсли понадобится помощь, жми /help";

    String otherBotsCommandMessage = "Привет *%s* \uD83D\uDC4B" +
            "\n\nЭтот супер бот \uD83E\uDD16 \uD83D\uDCAA поможет тебе научиться круто " +
            "считать \uD83D\uDC49 @kids\\_calculation\\_study\\_bot";

    String helpCommandMessage = "Этот бот напомнит тебе сколько дней осталось до твоего дня рождения" +
            "\n\u2023 Нажми /start, чтобы начать" +
            "\n\u2023 На вкладке /settings ты можешь установить или изменить дату рождения \uD83D\uDCC6 " +
            "или отменить отправку тебе уведомлений \uD83D\uDE2D, или включить их обратно \uD83D\uDE3B" +
            "\n\u2023 Тут \uD83D\uDC49 /otherbots ты найдешь другие наши супер боты \uD83E\uDD16 \uD83D\uDCAA" +
            "\n\nВыбирать команды также можно, нажав на кнопку *МЕНЮ*" +
            "\n\u2023С разработчиками бота можно связаться через /feedback";

    String feedbackMessage = "Направьте нам сообщение если:\n" +
            "\uD83E\uDEF5 вы обнаружили ошибку или\n" +
            "\uD83D\uDC4C у вас есть предложения по улучшению бота,\n" +
            "\uD83E\uDD1D или предложение о сотрудничестве";

    String replyToFeedback = "Спасибо \uD83D\uDE4F. Ваше сообщение направлено администратору \uD83D\uDEEB";

    //Services
    String feedBackInfo = "Пользователь с DB Id = %d и chatId = %d\n" +
            "Направил следующее сообщение:\n" +
            "%s\n" +
            "id сообщения = %d\n";

    String serviceThreadPoolInfo = "=== Thread Pool Status ===\n" +
            "Active Threads: %d\n" +
            "Pool Size: %d\n" +
            "Core Pool Size: %d\n" +
            "Max Pool Size: %d\n" +
            "Queue Size: %d\n" +
            "Completed Tasks for the Period: %d\n" +
            "Total Tasks for the Period: %d\n" +
            "============================";

    //logs
    String logInfoMessageException = "Ошибка при отправке сообщения в: {}\n текст: {}";

    String logInfoSendPhotoException = "Ошибка при отправке картинки с сообщением в: {}\n текст: {}";

    String logInfoCallBackMessageException = "Ошибка при отправке сообщения в: {} при нажатии: {}\n " +
            "текст: {}";

    String logLoadPictureException = "Ошибка при загрузке картинки, имя {}, текст {}";

    String logMainMenuCreation = "Не удалось создать меню {}";

    String logBotConstructor = "✅ Bot: конструктор вызван";

    String logUpdateHandlingError = "Ошибка при обработке update {}";

    String logSentToAdminFeedbackMessage = "Администратору направлено сообщение \n{}";

    String logNumberOfUsersForNotificationFound = "Found {} users for notifications";

}
