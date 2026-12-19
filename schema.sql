-- Схема БД курсового проекта «Приложение для управления событиями».
-- Hibernate (ddl-auto=update) создаёт таблицы сам, но этот скрипт удобен для отчёта
-- и для ручного создания базы: psql -U postgres -d cursq -f schema.sql

CREATE TABLE IF NOT EXISTS users (
    id       BIGSERIAL PRIMARY KEY,
    login    VARCHAR(64)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name     VARCHAR(128) NOT NULL
);

CREATE TABLE IF NOT EXISTS events (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    date_time        TIMESTAMP    NOT NULL,
    end_date_time    TIMESTAMP,
    all_day          BOOLEAN      NOT NULL DEFAULT FALSE,
    reminder_minutes INTEGER,
    place            VARCHAR(255) NOT NULL,
    creator_id  BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS participants (
    id       BIGSERIAL PRIMARY KEY,
    event_id BIGINT NOT NULL REFERENCES events (id) ON DELETE CASCADE,
    user_id  BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_participants_event_user UNIQUE (event_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_events_date_time ON events (date_time);
CREATE INDEX IF NOT EXISTS idx_participants_user ON participants (user_id);
