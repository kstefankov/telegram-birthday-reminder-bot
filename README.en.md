🇬🇧 [Read in English](README.en.md) | 🇷🇺 [Read in Russian](README.md)

# 🎂 Birthday Reminder Bot

> An educational Telegram bot for daily reminders of how many days, hours, and minutes remain until a birthday.  
> Features an inline calendar, leap year support, and correct Russian declensions.

## ✨ Features
- 📅 **Set birthday** via interactive calendar (year → month → day)
- 🔔 **Daily reminders** about approaching birthday – every morning at 9:00
- 🎉 **Birthday congratulations** with a picture
- 🧠 **Smart declensions** for days/hours/minutes (1 день, 2 дня, 5 дней)
- ⏱ **Random delay** for bulk sending (to avoid hitting Telegram limits)
- 🔕 **Disable notifications** from settings (auto‑disable when bot is blocked by user)
- 📨 **Feedback** – user messages are forwarded to the bot owner
- 📊 **Thread pool monitoring** – daily report to the owner
- 🌱 **Graceful shutdown** – all scheduled notifications are sent before termination

## 🛠 Tech Stack
| Component      | Technologies                                      |
|----------------|---------------------------------------------------|
| **Backend**    | Java 17, Spring Boot, Spring Data JPA, Spring Scheduling |
| **Telegram API** | Telegrambots 6.9.7.1 (Long Polling)             |
| **Database**   | MySQL, HikariCP, Hibernate                        |
| **Logging**    | SLF4J + Logback                                   |
| **Build**      | Maven, Lombok                                     |

## 📐 Project Architecture
- **`Bot`** – main controller class, processes incoming `Update`s and manages user states (`ConcurrentHashMap`).
- **`ActionHandler` + `MessageHandler` / `CallBackHandler`** – routing of commands, text messages, and inline button callbacks.
- **`SettingsCommand`** – full birthday selection logic using a custom **calendar** (dynamic keyboard generation, accounting for weekdays and leap years).
- **`NotificationScheduler`** – the bot’s heart:
    - `@Scheduled(cron = "0 0 9 * * *")` – runs every day at 9 AM.
    - For each user, a task is created in a `ScheduledExecutorService` with a random delay (0–10 seconds).
    - Calculates the next birthday (handles 29 February), computes difference in days/hours/minutes, sends a photo + message.
- **`DBExecutor`** – DAO layer: add new user, find by chatId, get list of subscribers for notifications.
- **`ThreadPoolMonitoring`** – once a day sends thread pool statistics to the owner (active threads, queue size, completed tasks).
- **Graceful Shutdown** – when the application stops, all remaining notifications are sent (30 second timeout).

## ⚙️ Configuration
| File                                   | Purpose                                                             |
|----------------------------------------|---------------------------------------------------------------------|
| standard `application.properties`      | Public settings (thread pool, Hikari, logging)                      |
| `config/application-secrets.properties`| Sensitive data (bot token, owner ID, database credentials, etc.)    |

Example `application-secrets.properties`:
```properties
BOT_TOKEN=your_bot_token
OWNER_ID=123456789
DB_USER=db_admin
DB_PWD=db_password
DB_URL=jdbc:mysql://localhost:3306/tb_birth?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Moscow
```


## 🔮 Possible Improvements
- 🧠 **Architecture refactoring:** introduce the **State** pattern to manage user states (instead of `ConcurrentHashMap<TbUserStates>`). Each state (`PROCEEDING`, `FEEDBACK`, `SETTING_BIRTHDAY`, etc.) would become a separate class with clear transition logic and message handling
- 🗓 **Time zone support:** currently uses the server’s system time
- 🌍 **Multi‑language support:** add language selection
- 📊 **More detailed statistics:** how many users set a birthday, how many disabled notifications
- 🐳 **Containerization:** Prepare `Dockerfile` and `docker-compose.yml` for quick deployment of the app and MySQL in an isolated environment
