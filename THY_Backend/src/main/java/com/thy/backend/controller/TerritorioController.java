package com.thy.backend.controller;

import com.thy.backend.model.Territorio;
import com.thy.backend.service.TerritorioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/territorios")
@Tag(name = "Territorios", description = "Catalogo de territorios exclusivos de The World Is Yours")
public class TerritorioController {

    private final TerritorioService territorioService;

    public TerritorioController(TerritorioService territorioService) {
        this.territorioService = territorioService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los territorios", description = "Obtiene el catalogo completo de territorios almacenados en PostgreSQL.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    public List<Territorio> listarTerritorios() {
        return territorioService.obtenerTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener territorio por ID", description = "Devuelve el detalle de un territorio segun su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Territorio encontrado"),
            @ApiResponse(responseCode = "404", description = "Territorio no encontrado")
    })
    public Territorio obtenerPorId(@PathVariable Long id) {
        return territorioService.obtenerPorId(id);
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo territorio", description = "Registra un nuevo territorio en la base de datos (requiere ROLE_ADMIN).")
    @ApiResponse(responseCode = "201", description = "Territorio creado")
    public ResponseEntity<Territorio> crearTerritorio(@RequestBody Territorio territorio) {
        return ResponseEntity.status(HttpStatus.CREATED).body(territorioService.guardar(territorio));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un territorio por ID", description = "Modifica los datos de un territorio existente (requiere ROLE_ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Territorio actualizado"),
            @ApiResponse(responseCode = "404", description = "Territorio no encontrado")
    })
    public Territorio actualizarTerritorio(@PathVariable Long id, @RequestBody Territorio nuevosDatos) {
        return territorioService.actualizar(id, nuevosDatos);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un territorio por ID", description = "Elimina un territorio del catalogo (requiere ROLE_ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Territorio eliminado"),
            @ApiResponse(responseCode = "404", description = "Territorio no encontrado")
    })
    public ResponseEntity<Void> eliminarTerritorio(@PathVariable Long id) {
        territorioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
