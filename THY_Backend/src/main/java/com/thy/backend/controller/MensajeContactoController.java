package com.thy.backend.controller;

import com.thy.backend.model.MensajeContacto;
import com.thy.backend.service.MensajeContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para los mensajes enviados desde Contacto.tsx.
 * - POST es publico para que cualquier visitante envie consultas.
 * - GET y DELETE requieren ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/contacto")
@Tag(name = "Contacto", description = "Recepcion y gestion de mensajes del formulario de contacto")
public class MensajeContactoController {

    private final MensajeContactoService mensajeContactoService;

    public MensajeContactoController(MensajeContactoService mensajeContactoService) {
        this.mensajeContactoService = mensajeContactoService;
    }

    /** Guarda un mensaje enviado desde el formulario Contacto.tsx en PostgreSQL */
    @PostMapping
    @Operation(
            summary = "Enviar mensaje de contacto",
            description = "Registra un nuevo mensaje de consulta en la tabla 'mensajes_contacto' de PostgreSQL."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "201 Created: SE GUARDO EL MENSAJE DE CONTACTO en PostgreSQL correctamente."),
            @ApiResponse(responseCode = "400", description = "400 Bad Request: Faltan campos obligatorios (nombre, email, asunto o mensaje).")
    })
    public ResponseEntity<MensajeContacto> enviarMensaje(@RequestBody MensajeContacto mensaje) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mensajeContactoService.guardar(mensaje));
    }

    /** Lista todos los mensajes recibidos (solo ROLE_ADMIN) */
    @GetMapping
    @Operation(
            summary = "Listar mensajes de contacto",
            description = "Obtiene todos los mensajes de contacto almacenados en PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE OBTUVIERON LOS MENSAJES DE CONTACTO desde PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Solo usuarios con ROLE_ADMIN pueden consultar mensajes.")
    })
    public List<MensajeContacto> listarMensajes() {
        return mensajeContactoService.obtenerTodos();
    }

    /** Elimina un mensaje de contacto por su ID (solo ROLE_ADMIN) */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar mensaje de contacto",
            description = "Elimina un mensaje de contacto especifico por su ID en PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "204 No Content: SE ELIMINO EL MENSAJE DE CONTACTO de PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Se requiere ROLE_ADMIN."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO el mensaje de contacto con ese ID.")
    })
    public ResponseEntity<Void> eliminarMensaje(@PathVariable Long id) {
        mensajeContactoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
