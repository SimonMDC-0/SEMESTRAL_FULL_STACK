package com.thy.backend.controller;

import com.thy.backend.model.Transaccion;
import com.thy.backend.service.TransaccionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transacciones")
@Tag(name = "Transacciones", description = "Solicitudes de adquisicion territorial y gestion en panel admin")
public class TransaccionController {

    private final TransaccionService transaccionService;

    public TransaccionController(TransaccionService transaccionService) {
        this.transaccionService = transaccionService;
    }

    @GetMapping
    @Operation(summary = "Listar transacciones", description = "Lista todas las transacciones registradas (requiere ROLE_ADMIN).")
    public List<Transaccion> listarTransacciones() {
        return transaccionService.obtenerTodas();
    }

    @PostMapping
    @Operation(summary = "Registrar solicitud de compra", description = "Crea una nueva solicitud de adquisicion territorial.")
    public ResponseEntity<Transaccion> crearTransaccion(@RequestBody Transaccion transaccion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transaccionService.crear(transaccion));
    }

    @PutMapping("/{codigo}/estado")
    @Operation(summary = "Actualizar estado de transaccion", description = "Actualiza el estado de una transaccion (requiere ROLE_ADMIN).")
    public Transaccion actualizarEstado(@PathVariable String codigo, @RequestBody Map<String, String> body) {
        String estado = body.getOrDefault("estado", "Completado");
        return transaccionService.actualizarEstado(codigo, estado);
    }

    @DeleteMapping("/by-code")
    @Operation(summary = "Eliminar transaccion por codigo", description = "Elimina una transaccion usando query param codigo (requiere ROLE_ADMIN).")
    public ResponseEntity<Void> eliminarPorCodigoParam(@RequestParam String codigo) {
        transaccionService.eliminarPorCodigo(codigo);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{codigo}")
    @Operation(summary = "Eliminar transaccion por codigo", description = "Elimina una transaccion especifica (requiere ROLE_ADMIN).")
    public ResponseEntity<Void> eliminarPorCodigo(@PathVariable String codigo) {
        transaccionService.eliminarPorCodigo(codigo);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Vaciar todas las transacciones", description = "Elimina todo el historial de transacciones (requiere ROLE_ADMIN).")
    public ResponseEntity<Void> eliminarTodas() {
        transaccionService.eliminarTodas();
        return ResponseEntity.noContent().build();
    }
}
