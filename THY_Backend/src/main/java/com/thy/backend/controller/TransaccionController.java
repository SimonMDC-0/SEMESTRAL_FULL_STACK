package com.thy.backend.controller;

import com.thy.backend.model.Transaccion;
import com.thy.backend.service.TransaccionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para transacciones / solicitudes de compra de territorios.
 * - POST es publico (lo llama PurchaseModal.tsx cuando un visitante o cliente solicita comprar).
 * - GET, PUT y DELETE requieren ROLE_ADMIN (consumidos desde PanelAdmin.tsx).
 */
@RestController
@RequestMapping("/api/transacciones")
@Tag(name = "Transacciones", description = "Solicitudes de adquisicion territorial y gestion en el panel administrativo")
public class TransaccionController {

    private final TransaccionService transaccionService;

    public TransaccionController(TransaccionService transaccionService) {
        this.transaccionService = transaccionService;
    }

    /** Lista todas las transacciones guardadas en PostgreSQL (solo ROLE_ADMIN) */
    @GetMapping
    @Operation(
            summary = "Listar transacciones",
            description = "Obtiene el historial completo de solicitudes y compras de territorios desde PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE OBTUVO EL HISTORIAL DE TRANSACCIONES desde PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Acceso denegado, solo ROLE_ADMIN puede ver las transacciones.")
    })
    public List<Transaccion> listarTransacciones() {
        return transaccionService.obtenerTodas();
    }

    /** Registra una nueva solicitud de adquisicion desde el modal de compra */
    @PostMapping
    @Operation(
            summary = "Registrar solicitud de compra",
            description = "Guarda una nueva solicitud de adquisicion territorial en la tabla 'transacciones' de PostgreSQL con estado 'Pendiente'."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "201 Created: SE REGISTRO LA SOLICITUD DE COMPRA / TRANSACCION en PostgreSQL."),
            @ApiResponse(responseCode = "400", description = "400 Bad Request: Faltan datos obligatorios (territorio, comprador o monto).")
    })
    public ResponseEntity<Transaccion> crearTransaccion(@RequestBody Transaccion transaccion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transaccionService.crear(transaccion));
    }

    /** Actualiza el estado de una transaccion (Completado, Pendiente, Cancelado) (solo ROLE_ADMIN) */
    @PutMapping("/{codigo}/estado")
    @Operation(
            summary = "Actualizar estado de transaccion",
            description = "Cambia el estado de una transaccion existente (por ejemplo a 'Completado' o 'Cancelado'). Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE ACTUALIZO EL ESTADO DE LA TRANSACCION en PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Se requiere ROLE_ADMIN."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO ninguna transaccion con ese codigo.")
    })
    public Transaccion actualizarEstado(@PathVariable String codigo, @RequestBody Map<String, String> body) {
        String estado = body.getOrDefault("estado", "Completado");
        return transaccionService.actualizarEstado(codigo, estado);
    }

    /** Elimina una transaccion enviando el codigo por query param (ej: ?codigo=%23TR-1024) */
    @DeleteMapping("/by-code")
    @Operation(
            summary = "Eliminar transaccion por codigo (query param)",
            description = "Elimina una transaccion especifica buscando por su codigo (util cuando el codigo incluye '#'). Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "204 No Content: SE ELIMINO LA TRANSACCION de PostgreSQL exitosamente."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Se requiere ROLE_ADMIN."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO la transaccion con el codigo indicado.")
    })
    public ResponseEntity<Void> eliminarPorCodigoParam(@RequestParam String codigo) {
        transaccionService.eliminarPorCodigo(codigo);
        return ResponseEntity.noContent().build();
    }

    /** Elimina una transaccion por su codigo en la ruta */
    @DeleteMapping("/{codigo}")
    @Operation(
            summary = "Eliminar transaccion por codigo (path)",
            description = "Elimina una transaccion especifica usando el codigo en la URL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "204 No Content: SE ELIMINO LA TRANSACCION de PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Se requiere ROLE_ADMIN."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO la transaccion con ese codigo.")
    })
    public ResponseEntity<Void> eliminarPorCodigo(@PathVariable String codigo) {
        transaccionService.eliminarPorCodigo(codigo);
        return ResponseEntity.noContent().build();
    }

    /** Vacia todas las transacciones registradas (solo ROLE_ADMIN) */
    @DeleteMapping
    @Operation(
            summary = "Vaciar todas las transacciones",
            description = "Elimina todo el historial de transacciones de PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "204 No Content: SE VACIO TODO EL HISTORIAL DE TRANSACCIONES en PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Se requiere ROLE_ADMIN.")
    })
    public ResponseEntity<Void> eliminarTodas() {
        transaccionService.eliminarTodas();
        return ResponseEntity.noContent().build();
    }
}
