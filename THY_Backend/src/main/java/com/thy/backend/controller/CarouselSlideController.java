package com.thy.backend.controller;

import com.thy.backend.model.CarouselSlide;
import com.thy.backend.service.CarouselSlideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para las diapositivas del carrusel principal (Hero).
 * - GET es publico (lo consume Carousel.tsx en Home).
 * - POST, PUT y DELETE requieren ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/carrusel")
@Tag(name = "Carrusel", description = "Diapositivas del banner principal (Hero) almacenadas en PostgreSQL")
public class CarouselSlideController {

    private final CarouselSlideService carouselSlideService;

    public CarouselSlideController(CarouselSlideService carouselSlideService) {
        this.carouselSlideService = carouselSlideService;
    }

    /** Devuelve todas las diapositivas del carrusel desde PostgreSQL */
    @GetMapping
    @Operation(
            summary = "Listar diapositivas del carrusel",
            description = "Obtiene todas las diapositivas configuradas para el banner principal de inicio desde PostgreSQL."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE OBTUVIERON LAS DIAPOSITIVAS DEL CARRUSEL desde PostgreSQL.")
    })
    public List<CarouselSlide> listarDiapositivas() {
        return carouselSlideService.obtenerTodas();
    }

    /** Agrega una nueva diapositiva al carrusel (solo ROLE_ADMIN) */
    @PostMapping
    @Operation(
            summary = "Crear diapositiva del carrusel",
            description = "Agrega una nueva diapositiva al banner principal en PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "201 Created: SE ANADIO LA DIAPOSITIVA AL CARRUSEL en PostgreSQL."),
            @ApiResponse(responseCode = "400", description = "400 Bad Request: Faltan el titulo o la descripcion de la diapositiva."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Se requiere ROLE_ADMIN para agregar diapositivas.")
    })
    public ResponseEntity<CarouselSlide> crearDiapositiva(@RequestBody CarouselSlide slide) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carouselSlideService.guardar(slide));
    }

    /** Actualiza una diapositiva del carrusel existente (solo ROLE_ADMIN) */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar diapositiva del carrusel",
            description = "Modifica el texto o imagen de una diapositiva existente por su ID. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE ACTUALIZO LA DIAPOSITIVA DEL CARRUSEL en PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Se requiere ROLE_ADMIN."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO la diapositiva con ese ID.")
    })
    public CarouselSlide actualizarDiapositiva(@PathVariable Long id, @RequestBody CarouselSlide slide) {
        return carouselSlideService.actualizar(id, slide);
    }

    /** Elimina una diapositiva del carrusel por ID (solo ROLE_ADMIN) */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar diapositiva del carrusel",
            description = "Elimina una diapositiva del carrusel por su ID en PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "204 No Content: SE ELIMINO LA DIAPOSITIVA DEL CARRUSEL de PostgreSQL."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Se requiere ROLE_ADMIN."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO la diapositiva con ese ID.")
    })
    public ResponseEntity<Void> eliminarDiapositiva(@PathVariable Long id) {
        carouselSlideService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
