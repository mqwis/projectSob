package com.example.cursq.service;

import com.example.cursq.dto.AuthRequest;
import com.example.cursq.dto.AuthResponse;
import com.example.cursq.entity.User;
import com.example.cursq.exception.ApiException;
import com.example.cursq.repository.UserRepository;
import com.example.cursq.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(AuthRequest request) {
        String login = trimToNull(request.getLogin());
        String password = trimToNull(request.getPassword());
        String name = trimToNull(request.getName());

        if (login == null || password == null || name == null) {
            throw ApiException.badRequest("Логин, пароль и имя обязательны");
        }
        if (login.length() < 3) {
            throw ApiException.badRequest("Логин должен быть не короче 3 символов");
        }
        if (password.length() < 4) {
            throw ApiException.badRequest("Пароль должен быть не короче 4 символов");
        }
        if (userRepository.existsByLogin(login)) {
            throw ApiException.conflict("Такой логин уже занят");
        }

        User user;
        try {
            user = userRepository.saveAndFlush(new User(login, passwordEncoder.encode(password), name));
        } catch (DataIntegrityViolationException exception) {
            // Параллельная регистрация с тем же логином прошла проверку existsByLogin раньше нас
            // и вставила запись первой — уникальный индекс БД отклонил нашу.
            throw ApiException.conflict("Такой логин уже занят");
        }
        return new AuthResponse(jwtService.createToken(user.getLogin()), user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest request) {
        String login = trimToNull(request.getLogin());
        String password = request.getPassword();

        if (login == null || password == null || password.isEmpty()) {
            throw ApiException.badRequest("Логин и пароль обязательны");
        }

        Optional<User> found = userRepository.findByLogin(login);
        if (found.isEmpty() || !passwordEncoder.matches(password, found.get().getPassword())) {
            throw ApiException.unauthorized("Неверный логин или пароль");
        }

        User user = found.get();
        return new AuthResponse(jwtService.createToken(user.getLogin()), user);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
