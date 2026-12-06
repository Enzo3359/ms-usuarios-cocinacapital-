package com.cocinacapital.ms_usuarios.service;

import com.cocinacapital.ms_usuarios.dto.LoginRequest;
import com.cocinacapital.ms_usuarios.dto.RegistroRequest;
import com.cocinacapital.ms_usuarios.dto.UsuarioDto;
import com.cocinacapital.ms_usuarios.exception.CorreoYaRegistradoException;
import com.cocinacapital.ms_usuarios.exception.CredencialesInvalidasException;
import com.cocinacapital.ms_usuarios.model.RolUsuario;
import com.cocinacapital.ms_usuarios.model.Usuario;
import com.cocinacapital.ms_usuarios.repository.UsuarioRepository;
import com.cocinacapital.ms_usuarios.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void registrar_creaUsuarioConRolCliente_cuandoCorreoNoExiste() {
        RegistroRequest request = new RegistroRequest("Ana", "ana@test.com", "123456");
        when(usuarioRepository.existsByCorreo("ana@test.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hash-123456");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(jwtService.generarToken(any(), eq("ana@test.com"), eq(RolUsuario.CLIENTE))).thenReturn("token-fake");

        UsuarioDto dto = usuarioService.registrar(request);

        assertThat(dto.getNombre()).isEqualTo("Ana");
        assertThat(dto.getCorreo()).isEqualTo("ana@test.com");
        assertThat(dto.getRol()).isEqualTo(RolUsuario.CLIENTE);
        assertThat(dto.getToken()).isEqualTo("token-fake");
    }

    @Test
    void registrar_lanzaExcepcion_cuandoCorreoYaExiste() {
        RegistroRequest request = new RegistroRequest("Ana", "ana@test.com", "123456");
        when(usuarioRepository.existsByCorreo("ana@test.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.registrar(request))
                .isInstanceOf(CorreoYaRegistradoException.class);

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void iniciarSesion_retornaDtoConToken_cuandoCredencialesValidas() {
        Usuario usuario = new Usuario("Ana", "ana@test.com", "hash-123456", RolUsuario.CLIENTE);
        LoginRequest request = new LoginRequest("ana@test.com", "123456");
        when(usuarioRepository.findByCorreo("ana@test.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("123456", "hash-123456")).thenReturn(true);
        when(jwtService.generarToken(any(), eq("ana@test.com"), eq(RolUsuario.CLIENTE))).thenReturn("token-fake");

        UsuarioDto dto = usuarioService.iniciarSesion(request);

        assertThat(dto.getCorreo()).isEqualTo("ana@test.com");
        assertThat(dto.getToken()).isEqualTo("token-fake");
    }

    @Test
    void iniciarSesion_lanzaExcepcion_cuandoUsuarioNoExiste() {
        LoginRequest request = new LoginRequest("fantasma@test.com", "123456");
        when(usuarioRepository.findByCorreo("fantasma@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.iniciarSesion(request))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void iniciarSesion_lanzaExcepcion_cuandoClaveIncorrecta() {
        Usuario usuario = new Usuario("Ana", "ana@test.com", "hash-123456", RolUsuario.CLIENTE);
        LoginRequest request = new LoginRequest("ana@test.com", "clave-mala");
        when(usuarioRepository.findByCorreo("ana@test.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("clave-mala", "hash-123456")).thenReturn(false);

        assertThatThrownBy(() -> usuarioService.iniciarSesion(request))
                .isInstanceOf(CredencialesInvalidasException.class);
    }
}
