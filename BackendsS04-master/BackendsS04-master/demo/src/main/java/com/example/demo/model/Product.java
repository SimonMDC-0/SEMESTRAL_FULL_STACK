package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {
    
    //#region ATRIBUTOS

    // Identifica el campo 'id' como el equivalente a la 
    // primary key en la BD
    @Id
    // Indico que la creacion de un elemento, su id lo crea la BD
    // de forma automatica e incremental
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double price;

    //#endregion

    //#region CONSTRUCTORES

    public Product() {
    }

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    //#endregion

    //#region GETTERS SETTERS

    public Long getId() {return id;}

    public String getName() {return name;    }

    public double getPrice() {return price;}

    public void setId(Long id) {this.id = id;}

    public void setName(String name) {this.name = name;}

    public void setPrice(double price) {this.price = price;}



    //#endregion

    
}
