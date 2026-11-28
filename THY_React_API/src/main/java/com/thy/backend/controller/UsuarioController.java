package com.thy.backend.controller;

import com.thy.backend.dto.UsuarioResponse;
import com.thy.backend.dto.UsuarioUpdateRequest;
import com.thy.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "API para consulta de perfil y administración de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    @Operation(summary = "Mi perfil", description = "Devuelve los datos del usuario autenticado mediante su token JWT.")
    public ResponseEntity<UsuarioResponse> miPerfil(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.obtenerPorCorreo(authentication.getName()));
    }

    @PutMapping("/me")
    @Operation(summary = "Actualizar mi perfil", description = "Permite al usuario autenticado actualizar sus propios datos.")
    public ResponseEntity<UsuarioResponse> actualizarMiPerfil(
            Authentication authentication,
            @Valid @RequestBody UsuarioUpdateRequest request
    ) {
        return ResponseEntity.ok(usuarioService.actualizarPorCorreo(authentication.getName(), request));
    }

    @GetMapping
    @Operation(summary = "Listar usuarios (ADMIN)", description = "Obtiene todos los usuarios registrados. Requiere ROLE_ADMIN.")
    public ResponseEntity<List<UsuarioResponse>> listarTodos() {
        return ResponseEntity.ok(usuarioService.obtenerTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID (ADMIN)", description = "Obtiene un usuario específico. Requiere ROLE_ADMIN.")
    public ResponseEntity<UsuarioResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario (ADMIN)", description = "Actualiza datos de un usuario por ID. Requiere ROLE_ADMIN.")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request
    ) {
        return ResponseEntity.ok(usuarioService.actualizarPorId(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario (ADMIN)", description = "Elimina un usuario por ID si no posee órdenes asociadas. Requiere ROLE_ADMIN.")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
