package com.thy.backend.controller;

import com.thy.backend.dto.ActualizarEstadoOrdenRequest;
import com.thy.backend.dto.OrdenRequest;
import com.thy.backend.dto.OrdenResponse;
import com.thy.backend.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@Tag(name = "Órdenes de Compra", description = "API para creación, consulta y gestión de órdenes de compra")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @PostMapping
    @Operation(summary = "Crear orden de compra", description = "Crea una nueva orden asociada al usuario autenticado y calcula el total en el servidor.")
    public ResponseEntity<OrdenResponse> crearOrden(
            Authentication authentication,
            @Valid @RequestBody OrdenRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ordenService.crearOrden(authentication.getName(), request));
    }

    @GetMapping("/mis-ordenes")
    @Operation(summary = "Mis órdenes", description = "Lista las órdenes de compra del usuario autenticado.")
    public ResponseEntity<List<OrdenResponse>> misOrdenes(Authentication authentication) {
        return ResponseEntity.ok(ordenService.obtenerMisOrdenes(authentication.getName()));
    }

    @GetMapping
    @Operation(summary = "Listar todas las órdenes (ADMIN)", description = "Lista todas las órdenes del sistema para el Panel Admin. Requiere ROLE_ADMIN.")
    public ResponseEntity<List<OrdenResponse>> listarTodas() {
        return ResponseEntity.ok(ordenService.obtenerTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener orden por ID", description = "Devuelve una orden si pertenece al usuario autenticado o si el usuario es ROLE_ADMIN.")
    public ResponseEntity<OrdenResponse> obtenerPorId(
            @PathVariable Long id,
            Authentication authentication
    ) {
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(ordenService.obtenerPorId(id, authentication.getName(), esAdmin));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de orden (ADMIN)", description = "Cambia el estado (PENDIENTE, COMPLETADO, CANCELADO). Requiere ROLE_ADMIN.")
    public ResponseEntity<OrdenResponse> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoOrdenRequest request
    ) {
        return ResponseEntity.ok(ordenService.actualizarEstado(id, request.estado()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar orden (ADMIN)", description = "Elimina una orden de compra por su ID. Requiere ROLE_ADMIN.")
    public ResponseEntity<Void> eliminarOrden(@PathVariable Long id) {
        ordenService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
