package com.thy.backend.controller;

import com.thy.backend.model.ArticuloBlog;
import com.thy.backend.service.ArticuloBlogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blog")
@Tag(name = "Blog", description = "Articulos y noticias del mercado territorial")
public class ArticuloBlogController {

    private final ArticuloBlogService articuloBlogService;

    public ArticuloBlogController(ArticuloBlogService articuloBlogService) {
        this.articuloBlogService = articuloBlogService;
    }

    @GetMapping
    @Operation(summary = "Listar articulos del blog", description = "Obtiene todos los articulos publicados.")
    public List<ArticuloBlog> listarArticulos() {
        return articuloBlogService.obtenerTodos();
    }

    @PostMapping
    @Operation(summary = "Crear articulo del blog", description = "Publica un nuevo articulo (requiere ROLE_ADMIN).")
    public ResponseEntity<ArticuloBlog> crearArticulo(@RequestBody ArticuloBlog articulo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articuloBlogService.guardar(articulo));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar articulo del blog", description = "Elimina un articulo por ID (requiere ROLE_ADMIN).")
    public ResponseEntity<Void> eliminarArticulo(@PathVariable Long id) {
        articuloBlogService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
