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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UsuarioDto registrar(RegistroRequest request) {
        if (usuarioRepository.existsByCorreo(request.correo())) {
            throw new CorreoYaRegistradoException(request.correo());
        }
        Usuario usuario = new Usuario(
                request.nombre(),
                request.correo(),
                passwordEncoder.encode(request.clave()),
                RolUsuario.CLIENTE
        );
        usuario = usuarioRepository.save(usuario);
        return construirDto(usuario);
    }

    public UsuarioDto iniciarSesion(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.correo())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!passwordEncoder.matches(request.clave(), usuario.getClave())) {
            throw new CredencialesInvalidasException();
        }
        return construirDto(usuario);
    }

    private UsuarioDto construirDto(Usuario usuario) {
        String token = jwtService.generarToken(usuario.getId(), usuario.getCorreo(), usuario.getRol());
        return new UsuarioDto(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getRol(), token);
    }
}
