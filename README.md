# StudyDeck

![Maven CI](https://github.com/arina-baglaeva/studydeck/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange)
![License](https://img.shields.io/badge/license-MIT-blue)

Веб-приложение для заучивания терминов, определений и английских слов через карточки и мини-игры. Помогает готовиться к зачётам и прокачивать английский для программирования.

## Возможности

- Колоды карточек: термин + определение / слово + перевод
- Импорт карточек из файла (`.txt`, `.csv`) — строки вида `термин - определение`
- Экспорт колоды в `.csv` с защитой от формул
- Режим «Карточки»: переворачиваешь карточку и отмечаешь «знаю / не знаю»
- Игра «Соедини»: сопоставь термины с определениями на время
- Тест с вариантами ответа
- Режим «Напиши ответ»
- Интервальное повторение по алгоритму SM-2 с учётом даты зачёта
- Статистика прогресса и серия дней подряд
- Регистрация и вход по email
- После пяти подряд неверных паролей вход в аккаунт блокируется на 15 минут
- Готовые наборы: «Java: основные термины», «IT English: базовые слова», «ООП и SOLID»
- Публичные колоды: можно открыть колоду другим пользователям и скопировать её себе
- Тёмная тема и адаптивная вёрстка для телефона
- REST API для колод (`/api/decks`)
- Профиль `prod` для PostgreSQL и запуск в Docker

После входа доступны только свои колоды, карточки и статистика. Старые и демонстрационные колоды без владельца сохраняются в базе и скрыты в интерфейсе.

## Стек

- Java 17
- Spring Boot 3 (Web, Data JPA, Validation, Security)
- Thymeleaf
- H2 Database (профиль `dev`), PostgreSQL (профиль `prod`)
- Maven

## Запуск

Открыть проект в IntelliJ IDEA и запустить `StudyDeckApplication`, затем перейти на http://localhost:8080.

Локальная консоль базы данных в профиле `dev`: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/studydeck`, пользователь `sa`, без пароля).

## Запуск в Docker

```bash
export STUDYDECK_DB_PASSWORD=change-me
docker compose up --build
```

Приложение будет доступно на http://localhost:8080 и будет подключено к PostgreSQL внутри compose-сети.

## Профиль prod

Для запуска с PostgreSQL без Docker:

```bash
export SPRING_PROFILES_ACTIVE=prod
export STUDYDECK_DB_URL=jdbc:postgresql://localhost:5432/studydeck
export STUDYDECK_DB_USERNAME=studydeck
export STUDYDECK_DB_PASSWORD=change-me
mvn spring-boot:run
```

Пароль базы данных и другие секреты передаются только через переменные окружения.

## REST API

API доступно только после входа и возвращает только колоды текущего пользователя.

- `GET /api/decks` — список своих колод с количеством карточек
- `GET /api/decks/{id}` — колода с карточками и параметрами повторения

Ошибки возвращаются в JSON: `{"error": "Колода не найдена"}`.
