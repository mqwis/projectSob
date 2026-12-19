package com.example.cursq.model;

public class RegisterRequest {

    private final String login;
    private final String password;
    private final String name;

    public RegisterRequest(String login, String password, String name) {
        this.login = login;
        this.password = password;
        this.name = name;
    }
}
