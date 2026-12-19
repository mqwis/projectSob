package com.example.cursq.service;

import com.example.cursq.dto.EventRequest;
import com.example.cursq.dto.EventResponse;
import com.example.cursq.dto.ParticipantResponse;
import com.example.cursq.entity.Event;
import com.example.cursq.entity.Participant;
import com.example.cursq.entity.User;
import com.example.cursq.exception.ApiException;
import com.example.cursq.repository.EventRepository;
import com.example.cursq.repository.ParticipantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class EventService {

    private static final Set<Integer> TIMED_REMINDERS = Set.of(0, 5, 15, 30, 60, 120, 1440, 2880, 10080);
    private static final Set<Integer> ALL_DAY_REMINDERS = Set.of(0, 1440, 2880, 10080);

    private record Schedule(LocalDateTime start, LocalDateTime end, boolean allDay, Integer reminderMinutes) {
    }

    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;

    public EventService(EventRepository eventRepository, ParticipantRepository participantRepository) {
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findAll(User viewer) {
        return toResponses(eventRepository.findAllWithCreator(), viewer);
    }

    @Transactional(readOnly = true)
    public EventResponse findById(Long id, User viewer) {
        Event event = requireEvent(id);
        return toResponse(event, viewer, false);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findMine(User user) {
        return toResponses(eventRepository.findByCreatorIdWithCreator(user.getId()), user);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findJoined(User user) {
        return toResponses(eventRepository.findJoinedByUser(user.getId()), user);
    }

    @Transactional
    public EventResponse create(EventRequest request, User creator) {
        String title = requireText(request.getTitle(), "Название события обязательно");
        String place = requireText(request.getPlace(), "Место события обязательно");
        Schedule schedule = parseSchedule(request);

        Event event = new Event(title, trimToEmpty(request.getDescription()), place, creator);
        event.changeSchedule(schedule.start(), schedule.end(), schedule.allDay(), schedule.reminderMinutes());
        return toResponse(eventRepository.save(event), creator, false);
    }

    @Transactional
    public EventResponse update(Long id, EventRequest request, User editor) {
        Event event = requireEvent(id);
        requireCreator(event, editor);

        String title = requireText(request.getTitle(), "Название события обязательно");
        String place = requireText(request.getPlace(), "Место события обязательно");
        Schedule schedule = parseSchedule(request);
        event.setTitle(title);
        event.setDescription(trimToEmpty(request.getDescription()));
        event.changeSchedule(schedule.start(), schedule.end(), schedule.allDay(), schedule.reminderMinutes());
        event.setPlace(place);

        return toResponse(eventRepository.save(event), editor, false);
    }

    @Transactional
    public void delete(Long id, User deleter) {
        Event event = requireEvent(id);
        requireCreator(event, deleter);

        participantRepository.deleteByEvent(event);
        eventRepository.delete(event);
    }

    @Transactional(readOnly = true)
    public List<ParticipantResponse> findParticipants(Long eventId) {
        requireEvent(eventId);
        List<ParticipantResponse> result = new ArrayList<>();
        for (Participant participant : participantRepository.findByEventIdWithUser(eventId)) {
            result.add(new ParticipantResponse(participant.getUser()));
        }
        return result;
    }

    @Transactional
    public void join(Long eventId, User user) {
        Event event = requireEvent(eventId);
        if (event.getCreator().getId().equals(user.getId())) {
            throw ApiException.badRequest("Вы создатель события, записываться на него не нужно");
        }
        if (participantRepository.existsByEventIdAndUserId(eventId, user.getId())) {
            throw ApiException.conflict("Вы уже записаны на это событие");
        }
        participantRepository.save(new Participant(event, user));
    }

    @Transactional
    public void leave(Long eventId, User user) {
        requireEvent(eventId);
        Participant participant = participantRepository.findByEventIdAndUserId(eventId, user.getId())
                .orElseThrow(() -> ApiException.notFound("Вы не записаны на это событие"));
        participantRepository.delete(participant);
    }

    /** Счётчик участников и признак записи считаются одним запросом на весь список, а не на каждое событие. */
    private List<EventResponse> toResponses(List<Event> events, User viewer) {
        List<Long> eventIds = new ArrayList<>();
        for (Event event : events) {
            eventIds.add(event.getId());
        }

        Map<Long, Long> counts = new HashMap<>();
        Set<Long> joined = new HashSet<>();
        if (!eventIds.isEmpty()) {
            for (Object[] row : participantRepository.countByEventIds(eventIds)) {
                counts.put((Long) row[0], (Long) row[1]);
            }
            if (viewer != null) {
                joined.addAll(participantRepository.findEventIdsJoinedByUser(viewer.getId(), eventIds));
            }
        }

        List<EventResponse> responses = new ArrayList<>();
        for (Event event : events) {
            long count = counts.getOrDefault(event.getId(), 0L);
            responses.add(new EventResponse(event, (int) count, joined.contains(event.getId())));
        }
        return responses;
    }

    private EventResponse toResponse(Event event, User viewer, boolean joined) {
        long participantCount = participantRepository.countByEventId(event.getId());
        boolean isJoined = joined || (viewer != null
                && participantRepository.existsByEventIdAndUserId(event.getId(), viewer.getId()));
        return new EventResponse(event, (int) participantCount, isJoined);
    }

    private Event requireEvent(Long id) {
        if (id == null) {
            throw ApiException.badRequest("Не указан идентификатор события");
        }
        Optional<Event> event = eventRepository.findById(id);
        return event.orElseThrow(() -> ApiException.notFound("Событие не найдено"));
    }

    private static void requireCreator(Event event, User user) {
        if (!event.getCreator().getId().equals(user.getId())) {
            throw ApiException.forbidden("Менять событие может только его создатель");
        }
    }

    private static Schedule parseSchedule(EventRequest request) {
        LocalDateTime start = parseDateTime(request.getDateTime());
        boolean allDay = request.isAllDay();
        if (allDay) {
            if (request.getEndDateTime() != null) {
                throw ApiException.badRequest("Для события на весь день конец не указывается");
            }
            start = start.toLocalDate().atStartOfDay();
        }

        LocalDateTime end = request.getEndDateTime() == null ? null : parseDateTime(request.getEndDateTime());
        if (end != null && !end.isAfter(start)) {
            throw ApiException.badRequest("Конец события должен быть позже начала");
        }

        Integer reminder = request.getReminderMinutes();
        Set<Integer> allowed = allDay ? ALL_DAY_REMINDERS : TIMED_REMINDERS;
        if (reminder != null && !allowed.contains(reminder)) {
            throw ApiException.badRequest("Недопустимое время напоминания");
        }
        return new Schedule(start, end, allDay, reminder);
    }

    private static LocalDateTime parseDateTime(String value) {
        String text = requireText(value, "Дата и время события обязательны");
        try {
            return LocalDateTime.parse(text);
        } catch (DateTimeParseException exception) {
            throw ApiException.badRequest("Дата и время должны быть в формате 2025-12-31T18:30:00");
        }
    }

    private static String requireText(String value, String message) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw ApiException.badRequest(message);
        }
        return text;
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
