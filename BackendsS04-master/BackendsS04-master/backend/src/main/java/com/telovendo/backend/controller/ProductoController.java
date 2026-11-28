package com.telovendo.backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.telovendo.backend.model.Producto;
import com.telovendo.backend.service.ProductoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "http://localhost:5173") // Permite peticiones desde React (vite)
@Tag(name="Productos", description = "Operaciones del catálogo de productos de la tienda \"Te lo vendo\"")
public class ProductoController {
    
    @Autowired
    private ProductoService productoService;

    // Endpoint tipo GET
    @GetMapping
    @Operation(
        summary = "Listar todos los productos del catálogo",
        description = "Obtiene el catálogo completo de productos almacenados en la BD"
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    public List<Producto> listarProductos(){
        return productoService.obtenerTodos();
    }

    // Endpoint tipo GET (id mediante)
    @GetMapping("/{id}")
    @Operation(
        summary = "Obtener productos por ID",
        description = "Busca y devuelve un producto especificio segun su identificador numerico"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public Producto obtenerPorId(@PathVariable Long id){
        return productoService.obtenerPorId(id);
    }

    // Endpoint tipo POST
    @PostMapping
    @Operation(
        summary = "Crea un nuevo productos",
        description = "Registra un nuevo producto en la BD"
    )
    @ApiResponse(responseCode = "200", description = "Producto creado")
    public Producto crearProducto(@RequestBody Producto producto){
        return productoService.guardar(producto);
    }

    // Endpoint tipo PUT
    @PutMapping("/{id}")
    @Operation(
        summary = "Actualiza un producto por su ID",
        description = "Busca y actualiza un producto especifico segun su identificador numerico"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto modificado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public Producto actualizarProducto(@PathVariable Long id,@RequestBody Producto nuevosDatos){
        return productoService.actualizar(id, nuevosDatos);
    }

    // Endpoint tipo DELETE
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Elimina un producto por su ID",
        description = "Busca y elimina un producto especifico segun su identificador numerico"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto eliminado"),
        @ApiResponse(responseCode = "404", description = "Producto no eliminado")
    })
    public void eliminarProducto(@PathVariable Long id){
        productoService.eliminar(id);
    }
}
