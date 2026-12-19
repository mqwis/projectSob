package com.example.cursq.security;

import com.example.cursq.entity.User;
import com.example.cursq.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Разбирает заголовок Authorization: Bearer &lt;token&gt; и кладёт пользователя
 * в SecurityContext. Если токена нет или он невалиден, запрос остаётся анонимным,
 * а решение о доступе принимает SecurityFilterChain.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(PREFIX)) {
            String login = jwtService.readLogin(header.substring(PREFIX.length()).trim());
            if (login != null) {
                Optional<User> user = userRepository.findByLogin(login);
                user.ifPresent(value ->
                        SecurityContextHolder.getContext().setAuthentication(CurrentUser.tokenFor(value)));
            }
        }
        chain.doFilter(request, response);
    }
}
