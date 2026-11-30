package com.ifce.eventif.config;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    public static final String COOKIE = "EVENTIF_TOKEN";

    private final SecretKey chave;
    private final Duration validade;
    private final boolean cookieSeguro;

    public JwtService(
            @Value("${JWT_SECRET:eventif-segredo-de-desenvolvimento-troque-em-producao-0123456789}") String segredo,
            @Value("${JWT_EXPIRACAO_MINUTOS:120}") long expiracaoMinutos,
            @Value("${JWT_COOKIE_SECURE:false}") boolean cookieSeguro) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.validade = Duration.ofMinutes(expiracaoMinutos);
        this.cookieSeguro = cookieSeguro;
    }

    /** Gera o JWT do usuário e o devolve já dentro de um cookie HttpOnly. */
    public ResponseCookie criarCookie(String email) {
        Instant agora = Instant.now();
        String token = Jwts.builder()
                .subject(email)
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plus(validade)))
                .signWith(chave)
                .compact();
        return ResponseCookie.from(COOKIE, token)
                .httpOnly(true)
                .secure(cookieSeguro)
                .sameSite("Lax")
                .path("/")
                .maxAge(validade)
                .build();
    }

    public Optional<String> lerEmail(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, COOKIE);
        if (cookie == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(
                    Jwts.parser().verifyWith(chave).build()
                            .parseSignedClaims(cookie.getValue())
                            .getPayload()
                            .getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public ResponseCookie limparCookie() {
        return ResponseCookie.from(COOKIE, "")
                .httpOnly(true)
                .secure(cookieSeguro)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
    }
}