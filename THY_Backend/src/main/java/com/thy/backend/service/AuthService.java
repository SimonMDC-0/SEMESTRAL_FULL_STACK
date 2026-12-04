package com.thy.backend.service;

import com.thy.backend.dto.AuthResponse;
import com.thy.backend.dto.LoginRequest;
import com.thy.backend.dto.RegisterRequest;
import com.thy.backend.model.Rol;
import com.thy.backend.model.Usuario;
import com.thy.backend.repository.RolRepository;
import com.thy.backend.repository.UsuarioRepository;
import com.thy.backend.security.CustomUserDetailsService;
import com.thy.backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse registrar(RegisterRequest request) {
        if (request == null || request.correo() == null || request.correo().trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electronico es obligatorio.");
        }
        if (request.nombre() == null || request.nombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (request.rut() == null || request.rut().trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }
        if (request.password() == null || request.password().length() < 6) {
            throw new IllegalArgumentException("La contrasena debe tener al menos 6 caracteres.");
        }

        String correoNormalizado = request.correo().trim().toLowerCase();
        String rutNormalizado = request.rut().trim().toUpperCase();

        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new IllegalArgumentException("El correo ya esta registrado.");
        }
        if (usuarioRepository.existsByRut(rutNormalizado)) {
            throw new IllegalArgumentException("El RUT ya esta registrado.");
        }

        Rol rolCliente = rolRepository.findByNombre("ROLE_CLIENTE")
                .orElseThrow(() -> new RuntimeException("Rol ROLE_CLIENTE no encontrado en la base de datos."));

        Usuario usuario = new Usuario(
                request.nombre().trim(),
                request.apellido() != null ? request.apellido().trim() : "",
                correoNormalizado,
                rutNormalizado,
                request.telefono() != null ? request.telefono().trim() : "",
                passwordEncoder.encode(request.password())
        );
        usuario.getRoles().add(rolCliente);

        usuarioRepository.save(usuario);

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getCorreo());
        String token = jwtService.generarToken(userDetails);

        return construirRespuesta(usuario, token);
    }

    public AuthResponse login(LoginRequest request) {
        if (request == null || request.correo() == null || request.password() == null) {
            throw new IllegalArgumentException("Debes ingresar correo y contrasena.");
        }

        String correoNormalizado = request.correo().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(correoNormalizado, request.password())
        );

        Usuario usuario = usuarioRepository.findByCorreo(correoNormalizado)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getCorreo());
        String token = jwtService.generarToken(userDetails);

        return construirRespuesta(usuario, token);
    }

    private AuthResponse construirRespuesta(Usuario usuario, String token) {
        List<String> roles = usuario.getRoles().stream()
                .map(Rol::getNombre)
                .toList();

        return new AuthResponse(
                token,
                usuario.getNombre(),
                usuario.getApellido() != null ? usuario.getApellido() : "",
                usuario.getCorreo(),
                roles
        );
    }
}
