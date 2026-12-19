package com.example.cursq.model;

public class AuthResponse {

    private Long userId;
    private String token;
    private String login;
    private String name;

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
