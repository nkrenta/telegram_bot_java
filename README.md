# Telegram Notification Bot (Java)

Telegram-бот для создания отложенных напоминаний, написанный на Java с использованием Spring Boot.

## Описание

Пользователь отправляет боту сообщение в формате `dd.MM.yyyy HH:mm <текст>`, бот сохраняет его в базу данных, и в указанное время (с точностью до минуты) отправляет напоминание обратно пользователю.

## Технологический стек

- **Spring Boot:** 2.6.5
- **Spring Web** — `spring-boot-starter-web`
- **Spring Data JPA** — `spring-boot-starter-data-jpa`
- **Telegram Bot API** — `com.github.pengrad:java-telegram-bot-api:5.7.0`
- **БД:** PostgreSQL
- **Миграции:** Liquibase (`liquibase-core`)
- **Сборка:** Maven (`mvnw` / `mvnw.cmd`)

## Архитектура

```
┌──────────────────┐        ┌────────────────────────────┐
│   Telegram API   │◄──────►│ TelegramBotUpdatesListener │
└──────────────────┘        │  - /start                  │
        ▲                   │  - парсинг даты/текста     │
        │                   └────────────┬───────────────┘
        │                                │ save
        │                                ▼
        │                   ┌────────────────────────────┐
        │                   │ NotificationTaskRepository │
        │                   │       (PostgreSQL)         │
        │                   └────────────┬───────────────┘
        │                                │ findNowNotification()
        │                                ▼
        │                   ┌────────────────────────────┐
        └───────────────────┤ ShedulerNotificationImpl   │
            SendMessage     │  @Scheduled каждую минуту  │
                            └────────────────────────────┘
```

## Формат пользовательских команд

| Команда | Описание |
|---|---|
| `/start` | Приветственное сообщение бота |
| `dd.MM.yyyy HH:mm <текст>` | Создание напоминания на указанные дату и время |

**Пример:**

```
01.06.2026 18:30 Поздравить коллег с окончанием спринта
```

Сообщение будет отправлено пользователю 1 июня 2026 года в 18:30.

## Конфигурация

Файл `src/main/resources/application.properties`:

```properties
spring.application.name=telegram_bot_java
spring.datasource.url= jdbc:postgresql://localhost:5432/telegramBot
spring.datasource.username= student
spring.datasource.password= chocolatefrog
spring.liquibase.change-log=classpath:liquibase/changelog-master.yml
telegram.bot.token=<your-telegram-bot-token>
```

Перед запуском необходимо:
1. Создать базу данных PostgreSQL `telegramBot`.
2. Получить токен бота у [@BotFather](https://t.me/BotFather) в Telegram и подставить его в `telegram.bot.token`.

## Схема базы данных

Таблица `notification_task` (создаётся Liquibase-миграцией `Scripts/users.sql`):

| Колонка | Тип | Описание |
|---|---|---|
| `id` | `bigint identity primary key` | Идентификатор |
| `chat_id` | `bigint not null` | ID чата Telegram |
| `message` | `text not null` | Текст напоминания |
| `notification_date_time` | `timestamp not null` | Дата и время отправки |

## Сборка и запуск

### Требования

- JDK 11+
- PostgreSQL (локально или в Docker)
- Telegram Bot Token

### Локальный запуск

```bash
# Сборка
./mvnw clean package

# Запуск
./mvnw spring-boot:run
```

На Windows:

```powershell
mvnw.cmd clean package
mvnw.cmd spring-boot:run
```

После старта приложения бот подключится к Telegram, миграции Liquibase выполнятся автоматически, и планировщик начнёт проверять таблицу `notification_task` каждую минуту.

## Замечания по коду

В проекте встречаются намеренные/случайные опечатки в именах пакетов и классов, которые стоит привести к единообразию при рефакторинге:

- Пакет `Service` (заглавная S) → `service`
- Пакет `sheduler` → `scheduler`
- Класс `ShedulerNotification` / `ShedulerNotificationImpl` → `SchedulerNotification` / `SchedulerNotificationImpl`

Также стоит обратить внимание:
- `application.properties` содержит учётные данные БД в открытом виде — лучше вынести в переменные окружения или внешний конфиг.
- `telegram.bot.token=<your-telegram-bot-token>` — обязательно заменить на реальный токен перед запуском.


## Используемые библиотеки

| Зависимость | Версия |
|---|---|
| `spring-boot-starter-web` | 2.6.5 (через parent) |
| `spring-boot-starter-data-jpa` | 2.6.5 (через parent) |
| `java-telegram-bot-api` | 5.7.0 |
| `postgresql` | (через parent) |
| `liquibase-core` | (через parent) |
| `spring-boot-starter-test` | (через parent) |
