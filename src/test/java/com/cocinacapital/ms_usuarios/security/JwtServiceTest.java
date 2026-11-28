package com.cocinacapital.ms_usuarios.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRETO = "llave-de-prueba-solo-para-tests-debe-tener-largo-suficiente-32bytes";
    private static final long MINUTOS_EXPIRACION = 60;

    private JwtService jwtService;
    private SecretKey llave;

    @BeforeEach
    void configurar() {
        jwtService = new JwtService(SECRETO, MINUTOS_EXPIRACION);
        llave = Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void generarToken_incluyeSubjectCorreoYRolComoClaims() {
        String token = jwtService.generarToken(1L, "ana@test.com", "cliente");

        Claims claims = Jwts.parser()
                .verifyWith(llave)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.get("correo", String.class)).isEqualTo("ana@test.com");
        assertThat(claims.get("rol", String.class)).isEqualTo("cliente");
    }

    @Test
    void generarToken_fijaExpiracionDespuesDeLaEmision() {
        String token = jwtService.generarToken(1L, "ana@test.com", "cliente");

        Claims claims = Jwts.parser()
                .verifyWith(llave)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }
}
