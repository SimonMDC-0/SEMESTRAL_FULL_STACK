package com.thy.backend.service;

import com.thy.backend.dto.UsuarioResponse;
import com.thy.backend.dto.UsuarioUpdateRequest;
import com.thy.backend.exception.ResourceNotFoundException;
import com.thy.backend.model.Rol;
import com.thy.backend.model.Usuario;
import com.thy.backend.repository.OrdenRepository;
import com.thy.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final OrdenRepository ordenRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            OrdenRepository ordenRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.ordenRepository = ordenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> obtenerTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public UsuarioResponse obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        return toResponse(usuario);
    }

    public UsuarioResponse obtenerPorCorreo(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + correo));
        return toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse actualizarPorCorreo(String correo, UsuarioUpdateRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + correo));
        return aplicarActualizacion(usuario, request);
    }

    @Transactional
    public UsuarioResponse actualizarPorId(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        return aplicarActualizacion(usuario, request);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario no encontrado con id: " + id);
        }
        if (!ordenRepository.findByUsuarioIdOrderByFechaDesc(id).isEmpty()) {
            throw new IllegalStateException("No se puede eliminar un usuario que tiene órdenes de compra asociadas.");
        }
        usuarioRepository.deleteById(id);
    }

    private UsuarioResponse aplicarActualizacion(Usuario usuario, UsuarioUpdateRequest request) {
        if (request.nombre() != null && !request.nombre().isBlank()) {
            usuario.setNombre(request.nombre().trim());
        }
        if (request.apellido() != null) {
            usuario.setApellido(request.apellido().trim());
        }
        if (request.telefono() != null) {
            usuario.setTelefono(request.telefono().trim());
        }
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        return toResponse(usuarioRepository.save(usuario));
    }

    private UsuarioResponse toResponse(Usuario u) {
        List<String> roles = u.getRoles().stream()
                .map(Rol::getNombre)
                .toList();

        return new UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getApellido(),
                u.getCorreo(),
                u.getRut(),
                u.getTelefono(),
                u.getFechaRegistro(),
                roles
        );
    }
}
