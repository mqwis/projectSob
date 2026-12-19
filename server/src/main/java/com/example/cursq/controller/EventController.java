package com.example.cursq.controller;

import com.example.cursq.dto.EventRequest;
import com.example.cursq.dto.EventResponse;
import com.example.cursq.dto.ParticipantResponse;
import com.example.cursq.entity.User;
import com.example.cursq.security.CurrentUser;
import com.example.cursq.service.EventService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventResponse> findAll() {
        return eventService.findAll(CurrentUser.get().orElse(null));
    }

    @GetMapping("/mine")
    public List<EventResponse> findMine() {
        return eventService.findMine(CurrentUser.require());
    }

    @GetMapping("/joined")
    public List<EventResponse> findJoined() {
        return eventService.findJoined(CurrentUser.require());
    }

    @GetMapping("/{id}")
    public EventResponse findById(@PathVariable Long id) {
        return eventService.findById(id, CurrentUser.get().orElse(null));
    }

    @PostMapping
    public EventResponse create(@Valid @RequestBody EventRequest request) {
        return eventService.create(request, CurrentUser.require());
    }

    @PutMapping("/{id}")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return eventService.update(id, request, CurrentUser.require());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        eventService.delete(id, CurrentUser.require());
    }

    @GetMapping("/{id}/participants")
    public List<ParticipantResponse> findParticipants(@PathVariable Long id) {
        return eventService.findParticipants(id);
    }

    @PostMapping("/{id}/join")
    public void join(@PathVariable Long id) {
        User user = CurrentUser.require();
        eventService.join(id, user);
    }

    @DeleteMapping("/{id}/join")
    public void leave(@PathVariable Long id) {
        User user = CurrentUser.require();
        eventService.leave(id, user);
    }
}
