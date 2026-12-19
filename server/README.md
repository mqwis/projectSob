# Сервер приложения для управления событиями

Java 17 + Spring Boot 3.5 + PostgreSQL. Клиент — Android-приложение из модуля `app`.

## Что нужно для запуска

- JDK 17
- PostgreSQL (локально, порт 5432)

## База данных

Создайте пустую базу — таблицы Hibernate создаст сам при первом запуске
(`spring.jpa.hibernate.ddl-auto=update`):

```bash
psql -U postgres -c "CREATE DATABASE cursq;"
```

Реквизиты подключения лежат в `server/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/cursq
spring.datasource.username=postgres
spring.datasource.password=123
```

Если у вас другой пароль или база называется иначе — поменяйте эти строки.

## Запуск сервера

```bash
./gradlew :server:bootRun
```

Сервер слушает `http://localhost:8080`. Проверка:
`GET http://localhost:8080/` отвечает строкой «Event Service API работает…».
Подробное описание API — в `server/README.md`.
используется `http://10.0.2.2:8080/`. Для реального телефона укажите IP компьютера
в локальной сети (например `http://192.168.1.10:8080/`), телефон и компьютер
должны быть в одной сети.

## Структура БД

| Таблица      | Колонки                                                        |
|--------------|----------------------------------------------------------------|
| `users`      | `id`, `login` (уникальный), `password` (BCrypt), `name`         |
| `events`     | `id`, `title`, `description`, `date_time`, `place`, `creator_id` → `users.id` |
| `participants` | `id`, `event_id` → `events.id`, `user_id` → `users.id`, уникальная пара (`event_id`, `user_id`) |

## REST API

Авторизация: JWT в заголовке `Authorization: Bearer <token>`.
Токен выдаётся при регистрации и входе. Дата-время — строка ISO-8601 без зоны:
`2025-12-31T18:30:00`.

### Аутентификация

| Метод | Путь                 | Токен | Тело / ответ |
|-------|----------------------|-------|--------------|
| POST  | `/api/auth/register` | нет   | тело `{"login","password","name"}` → `{"userId","token","login","name"}` |
| POST  | `/api/auth/login`    | нет   | тело `{"login","password"}` → `{"userId","token","login","name"}` |

### События

| Метод  | Путь                        | Токен | Описание |
|--------|-----------------------------|-------|----------|
| GET    | `/api/events`               | нет   | все события, сортировка по дате |
| GET    | `/api/events/{id}`          | нет   | одно событие |
| GET    | `/api/events/mine`          | да    | созданные мной события |
| GET    | `/api/events/joined`        | да    | события, на которые я записан |
| POST   | `/api/events`               | да    | создать: тело `{"title","description","dateTime","place"}` |
| PUT    | `/api/events/{id}`          | да    | изменить (только создатель) |
| DELETE | `/api/events/{id}`          | да    | удалить (только создатель) |
| GET    | `/api/events/{id}/participants` | да | участники: `[{"userId","login","name"}]` |
| POST   | `/api/events/{id}/join`     | да    | записаться на событие (создатель записаться не может) |
| DELETE | `/api/events/{id}/join`     | да    | отменить запись |

Объект события (в списках и одиночных ответах — один и тот же формат):

```json
{
  "id": 1,
  "title": "Семинар по Java",
  "description": "Разбор Spring Boot",
  "dateTime": "2025-12-31T18:30:00",
  "place": "Аудитория 312",
  "creatorId": 2,
  "creatorName": "Иван",
  "participantCount": 3,
  "joined": true
}
```

`joined` — записан ли текущий пользователь; без токена всегда `false`.

### Ошибки

Все ошибки приходят в едином виде, текст на русском:

```json
{ "message": "Событие не найдено" }
```

| Код | Когда |
|-----|-------|
| 400 | пустые обязательные поля, неверный формат `dateTime`, некорректное тело запроса, нечисловой `{id}` |
| 401 | нет/невалиден токен, неверный логин или пароль |
| 403 | попытка изменить чужое событие |
| 404 | событие не найдено, нет записи на событие, неизвестный адрес |
| 405 | метод не поддерживается для этого адреса |
| 409 | логин занят, повторная запись на событие |
| 415 | тело отправлено не как `application/json` |

## Пример работы через curl

```bash
# регистрация
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"login":"ivan","password":"1234","name":"Иван"}'

# вход
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"ivan","password":"1234"}' | jq -r .token)

# создание события
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Семинар по Java","description":"Spring Boot","dateTime":"2025-12-31T18:30:00","place":"Аудитория 312"}'

# список всех событий
curl http://localhost:8080/api/events

# запись на событие
curl -X POST http://localhost:8080/api/events/1/join -H "Authorization: Bearer $TOKEN"

# участники события
curl http://localhost:8080/api/events/1/participants -H "Authorization: Bearer $TOKEN"
```
