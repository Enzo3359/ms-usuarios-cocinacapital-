package com.cocinacapital.ms_usuarios.controller;

import com.cocinacapital.ms_usuarios.dto.LoginRequest;
import com.cocinacapital.ms_usuarios.dto.RegistroRequest;
import com.cocinacapital.ms_usuarios.dto.UsuarioDto;
import com.cocinacapital.ms_usuarios.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    @Test
    void registrar_retorna201ConElDtoDelServicio() {
        RegistroRequest request = new RegistroRequest("Ana", "ana@test.com", "123456");
        UsuarioDto dtoEsperado = new UsuarioDto(1L, "Ana", "ana@test.com", "cliente", "token-fake");
        when(usuarioService.registrar(request)).thenReturn(dtoEsperado);

        ResponseEntity<UsuarioDto> respuesta = usuarioController.registrar(request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(201);
        assertThat(respuesta.getBody()).isEqualTo(dtoEsperado);
    }

    @Test
    void iniciarSesion_retorna200ConElDtoDelServicio() {
        LoginRequest request = new LoginRequest("ana@test.com", "123456");
        UsuarioDto dtoEsperado = new UsuarioDto(1L, "Ana", "ana@test.com", "cliente", "token-fake");
        when(usuarioService.iniciarSesion(request)).thenReturn(dtoEsperado);

        ResponseEntity<UsuarioDto> respuesta = usuarioController.iniciarSesion(request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
        assertThat(respuesta.getBody()).isEqualTo(dtoEsperado);
    }
}
