package com.thy.backend.controller;

import com.thy.backend.model.ArticuloBlog;
import com.thy.backend.service.ArticuloBlogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para los articulos del Blog TWY.
 * - GET es publico (lo consume Blog.tsx en el frontend).
 * - POST, PUT y DELETE requieren ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/blog")
@Tag(name = "Blog", description = "Articulos y noticias del mercado territorial almacenados en PostgreSQL")
public class ArticuloBlogController {

    private final ArticuloBlogService articuloBlogService;

    public ArticuloBlogController(ArticuloBlogService articuloBlogService) {
        this.articuloBlogService = articuloBlogService;
    }

    /** Lista todos los articulos del blog desde PostgreSQL */
    @GetMapping
    @Operation(
            summary = "Listar articulos del blog",
            description = "Obtiene todos los articulos publicados del blog desde PostgreSQL."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE OBTUVO EL LISTADO DE ARTICULOS DEL BLOG desde PostgreSQL.")
    })
    public List<ArticuloBlog> listarArticulos() {
        return articuloBlogService.obtenerTodos();
    }

    /** Obtiene un articulo especifico del blog por ID */
    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener articulo del blog por ID",
            description = "Busca y devuelve un articulo del blog por su ID en PostgreSQL."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: ARTICULO DEL BLOG ENCONTRADO y devuelto correctamente."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO ningun articulo con ese ID.")
    })
    public ArticuloBlog obtenerPorId(@PathVariable Long id) {
        return articuloBlogService.obtenerPorId(id);
    }

    /** Publica un nuevo articulo en el blog (solo ROLE_ADMIN) */
    @PostMapping
    @Operation(
            summary = "Crear articulo del blog",
            description = "Publica un nuevo articulo en la tabla 'articulos_blog' de PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "201 Created: SE ANADIO Y PUBLICO EL NUEVO ARTICULO EN EL BLOG en PostgreSQL."),
            @ApiResponse(responseCode = "400", description = "400 Bad Request: Faltan titulo o resumen obligatorios en el articulo."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Solo usuarios con rol ROLE_ADMIN pueden publicar articulos.")
    })
    public ResponseEntity<ArticuloBlog> crearArticulo(@RequestBody ArticuloBlog articulo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articuloBlogService.guardar(articulo));
    }

    /** Actualiza un articulo existente del blog (solo ROLE_ADMIN) */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar articulo del blog",
            description = "Modifica el titulo, resumen, categoria o imagen de un articulo existente. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE ACTUALIZO EL ARTICULO DEL BLOG en PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Solo usuarios con ROLE_ADMIN pueden editar articulos."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO el articulo del blog con ese ID.")
    })
    public ArticuloBlog actualizarArticulo(@PathVariable Long id, @RequestBody ArticuloBlog articulo) {
        return articuloBlogService.actualizar(id, articulo);
    }

    /** Elimina un articulo del blog por ID (solo ROLE_ADMIN) */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar articulo del blog",
            description = "Elimina un articulo del blog por su ID de PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "204 No Content: SE ELIMINO EL ARTICULO DEL BLOG de PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Solo usuarios con ROLE_ADMIN pueden eliminar articulos."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO el articulo a eliminar con ese ID.")
    })
    public ResponseEntity<Void> eliminarArticulo(@PathVariable Long id) {
        articuloBlogService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
