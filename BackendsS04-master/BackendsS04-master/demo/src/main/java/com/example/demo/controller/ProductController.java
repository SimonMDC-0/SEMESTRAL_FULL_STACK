package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Product;
import com.example.demo.service.ProductService;



// Le indico que va a ser el controlador web REST de mi backend
@RestController
// Define la ruta base para todos los endpoints de esta clase que voy a utilizar desde el frontend
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;

    //#region METODOS
    
    // 1. Listar todos los productos en la BD
    @GetMapping
    public List<Product> listarProductos(){
        return productService.obtenerTodos();
    }

    // 2. Obtener un producto desde la BD por su id
    @GetMapping("/{id}")
    public Product obtenerPorId(@PathVariable Long id){
        return productService.obtenerPorId(id);
    }

    // 3. Crear un nuevo producto
    @PostMapping
    public Product creaProducto(@RequestBody Product product){
        return productService.guardar(product);
    }

    // 4. Actualizar un producto existente
    @PutMapping("/{id}")
    public Product actualizarProducto(@PathVariable Long id, @RequestBody Product productDetails){
        return productService.actualizar(id,productDetails);
    }

    // 5. Eliminar producto existente
    @DeleteMapping("/{id}")
    public void eliminarProducto(@PathVariable Long id){
        productService.eliminar(id);
    }

    //#endregion
}
