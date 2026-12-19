package com.example.cursq.model;

public class AuthRequest {

    private final String login;
    private final String password;

    public AuthRequest(String login, String password) {
        this.login = login;
        this.password = password;
    }
}
