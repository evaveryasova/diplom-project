package com.mentorship.mentorshipbackend.config;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Фильтр, который обрабатывает JWT токены для каждого входящего HTTP-запроса.
 * Проверяет наличие токена, извлекает имя пользователя и устанавливает контекст безопасности.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;

    /**
     * Основной метод фильтрации, выполняемый один раз на запрос.
     * @param request HTTP-запрос
     * @param response HTTP-ответ
     * @param filterChain цепочка фильтров
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Извлекаем заголовок авторизации
        final String authHeader = request.getHeader("Authorization");
        final String jwtToken;

        // Если токен отсутствует или не начинается с "Bearer ", продолжаем выполнение без аутентификации
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Получаем токен без префикса "Bearer "
        jwtToken = authHeader.substring(7);

        try {
            // Извлекаем имя пользователя из токена
            String username = jwtService.extractUsername(jwtToken);

            // Если пользователь существует и ещё не прошёл аутентификацию
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // Проверка на валидность токена
                if (jwtService.isTokenValid(jwtToken, userDetails.getUsername())) {
                    // Создание объекта аутентификации
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());

                    // Добавляем информацию о запросе
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Устанавливаем аутентификацию в контексте безопасности
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Ошибки при разборе токена или загрузке пользователя игнорируются
        }

        // Продолжаем выполнение цепочки фильтров
        filterChain.doFilter(request, response);
    }
}