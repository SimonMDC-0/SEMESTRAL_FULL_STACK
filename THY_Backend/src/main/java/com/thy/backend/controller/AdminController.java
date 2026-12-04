package com.thy.backend.controller;

import com.thy.backend.repository.TerritorioRepository;
import com.thy.backend.repository.TransaccionRepository;
import com.thy.backend.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administracion", description = "Metricas e informacion general del panel administrativo")
public class AdminController {

    private final TerritorioRepository territorioRepository;
    private final TransaccionRepository transaccionRepository;
    private final UsuarioRepository usuarioRepository;

    public AdminController(
            TerritorioRepository territorioRepository,
            TransaccionRepository transaccionRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.territorioRepository = territorioRepository;
        this.transaccionRepository = transaccionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/metricas")
    @Operation(summary = "Obtener metricas del panel", description = "Retorna conteos reales desde PostgreSQL (requiere ROLE_ADMIN).")
    public Map<String, Object> obtenerMetricas() {
        return Map.of(
                "territoriosActivos", territorioRepository.count(),
                "totalTransacciones", transaccionRepository.count(),
                "usuariosRegistrados", usuarioRepository.count()
        );
    }
}
