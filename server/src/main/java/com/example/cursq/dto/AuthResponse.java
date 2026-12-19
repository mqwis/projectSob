package com.example.cursq.dto;

import com.example.cursq.entity.User;

public class AuthResponse {

    private final Long userId;
    private final String token;
    private final String login;
    private final String name;

    public AuthResponse(String token, User user) {
        this.userId = user.getId();
        this.token = token;
        this.login = user.getLogin();
        this.name = user.getName();
    }

    public Long getUserId() {
        return userId;
    }

    public String getToken() {
        return token;
    }

    public String getLogin() {
        return login;
    }

    public String getName() {
        return name;
    }
}
