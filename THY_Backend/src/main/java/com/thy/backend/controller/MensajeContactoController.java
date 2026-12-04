package com.thy.backend.controller;

import com.thy.backend.model.MensajeContacto;
import com.thy.backend.service.MensajeContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacto")
@Tag(name = "Contacto", description = "Mensajes enviados desde el formulario de contacto")
public class MensajeContactoController {

    private final MensajeContactoService mensajeContactoService;

    public MensajeContactoController(MensajeContactoService mensajeContactoService) {
        this.mensajeContactoService = mensajeContactoService;
    }

    @PostMapping
    @Operation(summary = "Enviar mensaje de contacto", description = "Guarda un nuevo mensaje de consulta en PostgreSQL.")
    public ResponseEntity<MensajeContacto> enviarMensaje(@RequestBody MensajeContacto mensaje) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mensajeContactoService.guardar(mensaje));
    }

    @GetMapping
    @Operation(summary = "Listar mensajes de contacto", description = "Obtiene todos los mensajes recibidos (requiere ROLE_ADMIN).")
    public List<MensajeContacto> listarMensajes() {
        return mensajeContactoService.obtenerTodos();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mensaje de contacto", description = "Elimina un mensaje por ID (requiere ROLE_ADMIN).")
    public ResponseEntity<Void> eliminarMensaje(@PathVariable Long id) {
        mensajeContactoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
