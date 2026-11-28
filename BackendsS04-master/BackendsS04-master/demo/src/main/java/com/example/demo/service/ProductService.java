package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;

@Service
public class ProductService {
    
    //#region ATRIBUTOS

    // @Autorwired asigna (o "cablea") automaticamente el repositorio
    @Autowired
    // Repositorio con el que el servicio va a trabajar hacia la BD
    private ProductRepository productRepository;

    //#endregion

    //#region METODOS

    // 1. OBTENER TODOS: consulta todos los productos en la BD
    public List<Product> obtenerTodos(){
        List<Product> productos = productRepository.findAll();

        return productos;
    }

    // 2. OBTENER POR ID: obten 1 producto por su id
    // Si no lo encuentra, trae la excepcion de vuelta para manejarla
    public Product obtenerPorId(Long id){
        return productRepository.findById(id)
            .orElseThrow(()-> new RuntimeException("Producto no encontrado con id: " + id));
    }

    // 3. GUARDAR NUEVO PRODUCTO: guarda un nuevo producto en la BD
    public Product guardar(Product product){

        // Si no indico un producto, lanzo error
        if(product == null)
            throw new IllegalArgumentException("Los datos del producto no pueden ser nulos.");

        // Si no tiene nombre asignado, lanzo error
        if(product.getName() == null || product.getName().trim().isEmpty())
            throw new IllegalArgumentException("El nombre del producto es obligatorio y no puede estar vacío");

        // Si el precio es 0 o negativ, arrojo error
        if(product.getPrice() <= 0)
            throw new IllegalArgumentException("El precio no puede ser negativo ni cero");

        // Si nada fallo, le pido al repositorio que guarde en BD
        return productRepository.save(product);
    }

    // 4. ACTUALIZAR PRODUCTO POR ID: actualizamos la informacion de un producto identificado con su id
    public Product actualizar(Long id, Product productDetails){

        Product product = obtenerPorId(id);

        if(productDetails.getName() != null && productDetails.getName().trim().isEmpty() == false)
            product.setName(productDetails.getName());

        if(productDetails.getPrice() > 0)
            product.setPrice(productDetails.getPrice());

        return productRepository.save(product);
    }

    // 5. ELIMINAR: eliminamos un producto en la BD identificado por su id
    public void eliminar(Long id){
        // Si no existe el producto con ese id, lanzo error
        if(productRepository.existsById(id) == false)
            throw new RuntimeException("No se puede eliminar. Producto no encontrado con id: " + id);

        // Si lo encuentra, lo borra en la BD
        productRepository.deleteById(id);
    }


    //#endregion
}
