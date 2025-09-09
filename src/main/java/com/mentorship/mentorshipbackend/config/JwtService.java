package com.mentorship.mentorshipbackend.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Сервис для создания и валидации JWT-токенов.
 * Используется для авторизации пользователей в системе.
 */
@Service
public class JwtService {

    /** Секретный ключ для подписи JWT */
    @Value("${jwt.secret}")
    private String jwtSecret;

    /** Время жизни токена в миллисекундах */
    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    /**
     * Генерирует секретный ключ для подписи токена из строки-секрета.
     * @return Секретный ключ
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes()); // <-- Просто байты
    }

    /**
     * Генерация JWT токена для авторизованного пользователя.
     * @param userDetails Детали пользователя
     * @return Сформированный токен
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // Добавляем роли (authorities) в токен
        claims.put("authorities", userDetails.getAuthorities());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername()) // Устанавливаем subject — это email/username
                .setIssuedAt(new Date()) // Время создания
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs)) // Время истечения
                .signWith(getSigningKey(), SignatureAlgorithm.HS512) // Подписываем токен
                .compact();
    }

    /**
     * Извлекает имя пользователя (subject) из токена.
     * @param token JWT токен
     * @return Имя пользователя
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Извлекает определённый claim из токена с помощью переданной функции.
     * @param token JWT токен
     * @param claimsResolver Функция обработки claims
     * @return Значение claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claimsResolver.apply(claims);
    }

    /**
     * Проверяет, что токен действителен и принадлежит заданному пользователю.
     * @param token JWT токен
     * @param userEmail Email пользователя
     * @return true, если токен валиден
     */
    public boolean isTokenValid(String token, String userEmail) {
        return extractUsername(token).equals(userEmail) && !isTokenExpired(token);
    }

    /**
     * Проверяет, истёк ли срок действия токена.
     * @param token JWT токен
     * @return true, если токен просрочен
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Извлекает дату истечения срока действия токена.
     * @param token JWT токен
     * @return Дата истечения
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Извлекает все claims из токена.
     * @param token JWT токен
     * @return Все claims
     */
    public Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}