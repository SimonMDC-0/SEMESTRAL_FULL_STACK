package com.thy.backend.controller;

import com.thy.backend.model.Transaccion;
import com.thy.backend.repository.TerritorioRepository;
import com.thy.backend.repository.TransaccionRepository;
import com.thy.backend.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controlador REST para metricas reales del Dashboard administrativo (PanelAdmin.tsx).
 * Todas las cifras se calculan en tiempo real desde las tablas de PostgreSQL.
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administracion", description = "Metricas e indicadores calculados directamente desde PostgreSQL")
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

    /** Calcula y devuelve las metricas reales desde PostgreSQL (solo ROLE_ADMIN) */
    @GetMapping("/metricas")
    @Operation(
            summary = "Obtener metricas del panel admin",
            description = "Calcula territorios activos, transacciones registradas, usuarios registrados e ingresos totales reales desde PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE CALCULARON Y DEVOLVIERON LAS METRICAS REALES desde PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Acceso denegado, solo ROLE_ADMIN puede consultar metricas.")
    })
    public Map<String, Object> obtenerMetricas() {
        List<Transaccion> transacciones = transaccionRepository.findAll();

        // Suma real de montos de transacciones registradas (en USD)
        double sumaUsd = transacciones.stream()
                .mapToDouble(tx -> {
                    if (tx.getMontoNum() != null && tx.getMontoNum() > 0) {
                        return tx.getMontoNum();
                    }
                    if (tx.getMonto() != null) {
                        String soloDigitos = tx.getMonto().replaceAll("[^0-9]", "");
                        if (!soloDigitos.isEmpty()) {
                            return Double.parseDouble(soloDigitos);
                        }
                    }
                    return 0.0;
                })
                .sum();

        String ingresosFormateados = String.format(Locale.US, "$%.1fM", sumaUsd / 1_000_000.0);

        return Map.of(
                "territoriosActivos", territorioRepository.count(),
                "territoriosVendidos", transacciones.size(),
                "totalTransacciones", transacciones.size(),
                "usuariosRegistrados", usuarioRepository.count(),
                "ingresosDelMes", ingresosFormateados
        );
    }
}
