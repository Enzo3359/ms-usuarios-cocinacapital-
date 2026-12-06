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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsuarioDto registrar(RegistroRequest request) {
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new CorreoYaRegistradoException(request.getCorreo());
        }
        Usuario usuario = new Usuario(
                request.getNombre(),
                request.getCorreo(),
                passwordEncoder.encode(request.getClave()),
                RolUsuario.CLIENTE
        );
        usuario = usuarioRepository.save(usuario);
        return construirDto(usuario);
    }

    public UsuarioDto iniciarSesion(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreo())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!passwordEncoder.matches(request.getClave(), usuario.getClave())) {
            throw new CredencialesInvalidasException();
        }
        return construirDto(usuario);
    }

    private UsuarioDto construirDto(Usuario usuario) {
        String token = jwtService.generarToken(usuario.getId(), usuario.getCorreo(), usuario.getRol());
        return new UsuarioDto(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getRol(), token);
    }
}
