package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Product;

// @Repository indica que esto funcionara como repositorio hacia la BD
@Repository
// Esta interfaz DEBE heredar de JpaRepository, indicando la clase de
// la entidad (Product) y el tipo de su PK en BD (Long)
public interface ProductRepository extends JpaRepository<Product,Long>{
    
}
