package com.ipn.burritolector.service;

import com.ipn.burritolector.dto.AuthResponse;
import com.ipn.burritolector.dto.LoginRequest;
import com.ipn.burritolector.dto.RegistroRequest;
import com.ipn.burritolector.exception.ApiException;
import com.ipn.burritolector.model.Rol;
import com.ipn.burritolector.model.Usuario;
import com.ipn.burritolector.repository.UsuarioRepository;
import com.ipn.burritolector.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthResponse registrar(RegistroRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (usuarios.existsByCorreo(correo)) {
            throw ApiException.conflicto("Ya existe una cuenta con ese correo");
        }
        Usuario u = new Usuario();
        u.setNombreCompleto(req.nombreCompleto().trim());
        u.setCorreo(correo);
        u.setClave(encoder.encode(req.clave()));
        u.setRol(Rol.LECTOR);
        return respuesta(usuarios.save(u));
    }

    public AuthResponse login(LoginRequest req, Rol rolRequerido) {
        if (req.correo() == null || req.clave() == null) {
            throw ApiException.noAutorizado("Correo o clave incorrectos");
        }
        String correo = req.correo().trim().toLowerCase();

        Usuario u = usuarios.findByCorreo(correo)
                .filter(x -> x.getRol() == rolRequerido)
                .filter(x -> encoder.matches(req.clave(), x.getClave()))
                .orElseThrow(() -> ApiException.noAutorizado("Correo o clave incorrectos"));
        return respuesta(u);
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(
                jwtService.generar(u),
                "Bearer",
                u.getId(),
                u.getNombreCompleto(),
                u.getCorreo(),
                u.getRol().name()
        );
    }
}
