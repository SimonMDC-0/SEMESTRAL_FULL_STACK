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

/**
 * Controlador REST para el catalogo de territorios (paises).
 * - GET es publico (lo consumen Home.tsx, Productos.tsx y DetalleProducto.tsx).
 * - POST, PUT y DELETE requieren rol ROLE_ADMIN (consumidos desde AgregarProducto.tsx y EditarTerritorios.tsx).
 */
@RestController
@RequestMapping("/api/territorios")
@Tag(name = "Territorios", description = "Catalogo de territorios exclusivos de The World Is Yours almacenados en PostgreSQL")
public class TerritorioController {

    private final TerritorioService territorioService;

    public TerritorioController(TerritorioService territorioService) {
        this.territorioService = territorioService;
    }

    /** Devuelve todos los territorios guardados en PostgreSQL */
    @GetMapping
    @Operation(
            summary = "Listar todos los territorios",
            description = "Consulta y retorna el listado completo de territorios disponibles desde la base de datos PostgreSQL."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE OBTUVO EL LISTADO DE TERRITORIOS desde PostgreSQL correctamente.")
    })
    public List<Territorio> listarTerritorios() {
        return territorioService.obtenerTodos();
    }

    /** Devuelve el detalle de un territorio por su ID */
    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener territorio por ID",
            description = "Busca y devuelve el detalle completo de un territorio segun su identificador numerico en PostgreSQL."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: TERRITORIO ENCONTRADO y devuelto desde PostgreSQL."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO EXISTE un territorio con el ID indicado.")
    })
    public Territorio obtenerPorId(@PathVariable Long id) {
        return territorioService.obtenerPorId(id);
    }

    /** Crea un nuevo territorio en PostgreSQL (solo ROLE_ADMIN) */
    @PostMapping
    @Operation(
            summary = "Crear un nuevo territorio",
            description = "Registra un nuevo territorio en la tabla 'territorios' de PostgreSQL. Requiere token JWT con ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "201 Created: SE ANADIO EL NUEVO TERRITORIO a la base de datos PostgreSQL."),
            @ApiResponse(responseCode = "400", description = "400 Bad Request: Faltan datos obligatorios o el precio/superficie no son validos."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: No enviaste token JWT en Authorization: Bearer <token>."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Tu usuario no tiene el rol ROLE_ADMIN necesario para crear territorios.")
    })
    public ResponseEntity<Territorio> crearTerritorio(@RequestBody Territorio territorio) {
        return ResponseEntity.status(HttpStatus.CREATED).body(territorioService.guardar(territorio));
    }

    /** Actualiza los datos de un territorio existente (solo ROLE_ADMIN) */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar un territorio por ID",
            description = "Modifica el nombre, superficie, poblacion, precio o detalles de un territorio existente. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: SE ACTUALIZO EL TERRITORIO correctamente en PostgreSQL."),
            @ApiResponse(responseCode = "400", description = "400 Bad Request: Datos invalidos en el cuerpo de la peticion."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Solo un usuario con ROLE_ADMIN puede editar territorios."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO el territorio con el ID especificado.")
    })
    public Territorio actualizarTerritorio(@PathVariable Long id, @RequestBody Territorio nuevosDatos) {
        return territorioService.actualizar(id, nuevosDatos);
    }

    /** Elimina un territorio de PostgreSQL por su ID (solo ROLE_ADMIN) */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar un territorio por ID",
            description = "Elimina permanentemente un territorio del catalogo en PostgreSQL. Requiere ROLE_ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "204 No Content: SE ELIMINO EL TERRITORIO de PostgreSQL exitosamente."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Token JWT ausente o invalido."),
            @ApiResponse(responseCode = "403", description = "403 Forbidden: Solo un usuario con ROLE_ADMIN puede eliminar territorios."),
            @ApiResponse(responseCode = "404", description = "404 Not Found: NO SE ENCONTRO el territorio a eliminar con ese ID.")
    })
    public ResponseEntity<Void> eliminarTerritorio(@PathVariable Long id) {
        territorioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
