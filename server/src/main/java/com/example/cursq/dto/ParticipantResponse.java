package com.example.cursq.dto;

import com.example.cursq.entity.User;

public class ParticipantResponse {

    private final Long userId;
    private final String login;
    private final String name;

    public ParticipantResponse(User user) {
        this.userId = user.getId();
        this.login = user.getLogin();
        this.name = user.getName();
    }

    public Long getUserId() {
        return userId;
    }

    public String getLogin() {
        return login;
    }

    public String getName() {
        return name;
    }
}
