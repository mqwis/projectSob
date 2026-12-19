package com.example.cursq.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RootController {

    @GetMapping("/")
    public String index() {
        return "Event Service API работает. Описание эндпоинтов — в README проекта.";
    }
}
