package com.cocinacapital.ms_usuarios.security;

import com.cocinacapital.ms_usuarios.dto.ErrorDto;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limita los intentos de login y registro por IP para mitigar fuerza bruta y
 * credential stuffing. Ventana deslizante simple en memoria: alcanza para una
 * sola instancia; si el servicio se escala horizontalmente hay que mover el
 * contador a un store compartido (ej. Redis).
 */
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> RUTAS_LIMITADAS = Set.of("/api/usuarios/login", "/api/usuarios/registro");
    private static final int MAX_INTENTOS = 10;
    private static final Duration VENTANA = Duration.ofMinutes(15);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ConcurrentHashMap<String, Intento> intentosPorClave = new ConcurrentHashMap<>();

    private record Intento(int conteo, Instant inicioVentana) {
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (!RUTAS_LIMITADAS.contains(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clave = request.getRequestURI() + "|" + request.getRemoteAddr();
        if (!permitir(clave)) {
            log.warn("Rate limit excedido para {}", clave);
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(objectMapper.writeValueAsString(
                    new ErrorDto(429, "Demasiados intentos, intenta de nuevo en unos minutos", null)
            ));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean permitir(String clave) {
        Instant ahora = Instant.now();
        Intento actualizado = intentosPorClave.compute(clave, (k, previo) -> {
            if (previo == null || ahora.isAfter(previo.inicioVentana().plus(VENTANA))) {
                return new Intento(1, ahora);
            }
            return new Intento(previo.conteo() + 1, previo.inicioVentana());
        });
        return actualizado.conteo() <= MAX_INTENTOS;
    }
}
