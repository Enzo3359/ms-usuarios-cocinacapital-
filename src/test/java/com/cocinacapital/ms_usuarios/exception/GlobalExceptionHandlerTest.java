package com.cocinacapital.ms_usuarios.exception;

import com.cocinacapital.ms_usuarios.dto.ErrorDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void manejarCorreoDuplicado_retorna409ConMensaje() {
        ResponseEntity<ErrorDto> respuesta =
                handler.manejarCorreoDuplicado(new CorreoYaRegistradoException("ana@test.com"));

        assertThat(respuesta.getStatusCode().value()).isEqualTo(409);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().getMensaje()).contains("ana@test.com");
    }

    @Test
    void manejarCredenciales_retorna401() {
        ResponseEntity<ErrorDto> respuesta =
                handler.manejarCredenciales(new CredencialesInvalidasException());

        assertThat(respuesta.getStatusCode().value()).isEqualTo(401);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().getMensaje()).isEqualTo("Correo o clave incorrectos");
    }

    @Test
    void manejarValidacion_retorna400ConErroresPorCampo() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "registroRequest");
        bindingResult.addError(new FieldError("registroRequest", "correo", "El correo debe ser válido"));

        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(mock(MethodParameter.class), bindingResult);

        ResponseEntity<ErrorDto> respuesta = handler.manejarValidacion(ex);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(400);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().getErrores()).containsEntry("correo", "El correo debe ser válido");
    }
}
