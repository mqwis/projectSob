package com.example.cursq;

import com.example.cursq.dto.EventResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Сквозные проверки REST API на in-memory H2 (режим совместимости с PostgreSQL).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EventApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registersAndLogsIn() throws Exception {
        String token = register("ivan", "1234", "Иван");

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("login", "ivan", "password", "1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.login").value("ivan"))
                .andExpect(jsonPath("$.userId").isNumber());

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", "Семинар", "description", "", "dateTime",
                                "2025-12-31T18:30:00", "place", "Аудитория 312")))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsDuplicateLogin() throws Exception {
        register("petr", "1234", "Пётр");

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("login", "petr", "password", "1234", "name", "Пётр")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Такой логин уже занят"));
    }

    @Test
    void rejectsBadCredentialsAndMissingToken() throws Exception {
        register("olga", "1234", "Ольга");

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("login", "olga", "password", "wrong")))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", "Чужое", "description", "", "dateTime",
                                "2025-12-31T18:30:00", "place", "Тут")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Требуется авторизация"));
    }

    @Test
    void validatesEventBody() throws Exception {
        String token = register("anna", "1234", "Анна");

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", "   ", "place", "Тут", "dateTime", "2025-12-31T18:30:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Название события обязательно"));

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", "Событие", "place", "Тут", "dateTime", "завтра")))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", "Событие", "dateTime", "2025-12-31T18:30:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Место события обязательно"));

        String tooLongTitle = "я".repeat(201);
        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", tooLongTitle, "place", "Тут", "dateTime", "2025-12-31T18:30:00")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadRequestInsteadOfServerError() throws Exception {
        String token = register("maks", "1234", "Максим");

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{не json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректное тело запроса"));

        mvc.perform(get("/api/events/abc"))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/events").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void createsUpdatesAndDeletesOwnEvent() throws Exception {
        String token = register("sergey", "1234", "Сергей");
        long eventId = createEvent(token, "Лекция");

        mvc.perform(get("/api/events/{id}", eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Лекция"))
                .andExpect(jsonPath("$.creatorName").value("Сергей"))
                .andExpect(jsonPath("$.participantCount").value(0))
                .andExpect(jsonPath("$.joined").value(false));

        mvc.perform(put("/api/events/{id}", eventId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", "Лекция (перенос)", "place", "Аудитория 1",
                                "dateTime", "2026-01-10T09:00:00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Лекция (перенос)"));

        mvc.perform(delete("/api/events/{id}", eventId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mvc.perform(get("/api/events/{id}", eventId))
                .andExpect(status().isNotFound());
    }

    @Test
    void forbidsForeignEventChanges() throws Exception {
        String owner = register("owner", "1234", "Владелец");
        String stranger = register("stranger", "1234", "Гость");
        long eventId = createEvent(owner, "Закрытая встреча");

        mvc.perform(put("/api/events/{id}", eventId)
                        .header("Authorization", "Bearer " + stranger)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", "Взлом", "place", "Тут", "dateTime", "2026-01-10T09:00:00")))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/events/{id}", eventId)
                        .header("Authorization", "Bearer " + stranger))
                .andExpect(status().isForbidden());
    }

    @Test
    void joinsLeavesAndListsParticipants() throws Exception {
        String owner = register("leader", "1234", "Лидер");
        String guest = register("guest", "1234", "Гость");
        long eventId = createEvent(owner, "Митинг");

        mvc.perform(post("/api/events/{id}/join", eventId).header("Authorization", "Bearer " + guest))
                .andExpect(status().isOk());

        mvc.perform(post("/api/events/{id}/join", eventId).header("Authorization", "Bearer " + guest))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/events/{id}", eventId).header("Authorization", "Bearer " + guest))
                .andExpect(jsonPath("$.joined").value(true))
                .andExpect(jsonPath("$.participantCount").value(1));

        mvc.perform(get("/api/events/{id}/participants", eventId)
                        .header("Authorization", "Bearer " + guest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].login").value("guest"))
                .andExpect(jsonPath("$[0].name").value("Гость"));

        mvc.perform(get("/api/events/joined").header("Authorization", "Bearer " + guest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(eventId));

        mvc.perform(delete("/api/events/{id}/join", eventId).header("Authorization", "Bearer " + guest))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/events/{id}/join", eventId).header("Authorization", "Bearer " + guest))
                .andExpect(status().isNotFound());
    }

    @Test
    void creatorCannotJoinOwnEvent() throws Exception {
        String token = register("self", "1234", "Сам");
        long eventId = createEvent(token, "Своё");

        mvc.perform(post("/api/events/{id}/join", eventId).header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsEventsForOwnerAndViewer() throws Exception {
        String owner = register("author", "1234", "Автор");
        String viewer = register("reader", "1234", "Читатель");
        long first = createEvent(owner, "Первое", "2026-03-01T10:00:00");
        long second = createEvent(owner, "Второе", "2026-02-01T10:00:00");
        mvc.perform(post("/api/events/{id}/join", second).header("Authorization", "Bearer " + viewer))
                .andExpect(status().isOk());

        MvcResult mine = mvc.perform(get("/api/events/mine").header("Authorization", "Bearer " + owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(second))
                .andExpect(jsonPath("$[1].id").value(first))
                .andReturn();
        assertThat(readJson(mine).get(0).get("title").asText()).isEqualTo("Второе");

        mvc.perform(get("/api/events").header("Authorization", "Bearer " + viewer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.title == 'Второе')].joined").value(true))
                .andExpect(jsonPath("$[?(@.title == 'Второе')].participantCount").value(1));
    }

    @Test
    void storesEndTimeAndReminderAndRejectsInvalidSchedule() throws Exception {
        String token = register("dana", "1234", "Дана");

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Концерт\",\"place\":\"Зал\",\"dateTime\":\"2026-02-01T19:00:00\","
                                + "\"endDateTime\":\"2026-02-01T21:00:00\",\"reminderMinutes\":15}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endDateTime").value("2026-02-01T21:00:00"))
                .andExpect(jsonPath("$.reminderMinutes").value(15))
                .andExpect(jsonPath("$.allDay").value(false));

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Концерт\",\"place\":\"Зал\",\"dateTime\":\"2026-02-01T19:00:00\","
                                + "\"endDateTime\":\"2026-02-01T18:00:00\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Концерт\",\"place\":\"Зал\",\"dateTime\":\"2026-02-01T19:00:00\","
                                + "\"reminderMinutes\":4320}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"День рождения\",\"place\":\"Дом\",\"dateTime\":\"2026-02-01T00:00:00\","
                                + "\"allDay\":true,\"reminderMinutes\":60}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"День рождения\",\"place\":\"Дом\",\"dateTime\":\"2026-02-01T00:00:00\","
                                + "\"allDay\":true,\"reminderMinutes\":1440}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allDay").value(true))
                .andExpect(jsonPath("$.endDateTime").isEmpty());
    }

    private String register(String login, String password, String name) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("login", login, "password", password, "name", name)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        return body.get("token").asText();
    }

    private long createEvent(String token, String title) throws Exception {
        return createEvent(token, title, "2025-12-31T18:30:00");
    }

    private long createEvent(String token, String title, String dateTime) throws Exception {
        MvcResult result = mvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("title", title, "description", "Описание", "dateTime", dateTime,
                                "place", "Аудитория 312")))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        return body.get("id").asLong();
    }

    private JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private String json(String... keyValues) throws Exception {
        com.fasterxml.jackson.databind.node.ObjectNode node = objectMapper.createObjectNode();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            node.put(keyValues[i], keyValues[i + 1]);
        }
        return objectMapper.writeValueAsString(node);
    }
}
