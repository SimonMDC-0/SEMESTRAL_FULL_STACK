package com.thy.backend.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(length = 1500)
    private String descripcion;

    @Column(nullable = false)
    private Double precio;

    private Double superficieNum;

    private Long poblacionNum;

    private String categoria;

    private String atributo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String urlImagen;

    private String altImagen;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "producto_caracteristicas", joinColumns = @JoinColumn(name = "producto_id"))
    @Column(name = "caracteristica", length = 500)
    private List<String> caracteristicas = new ArrayList<>();

    @Column(nullable = false)
    private Boolean destacado = false;

    @Column(nullable = false)
    private Boolean oferta = false;

    @Column(nullable = false)
    private Integer stock = 1;

    public Producto() {}

    public Producto(
            String nombre,
            String descripcion,
            Double precio,
            Double superficieNum,
            Long poblacionNum,
            String categoria,
            String atributo,
            String urlImagen,
            String altImagen,
            List<String> caracteristicas,
            Boolean destacado,
            Boolean oferta,
            Integer stock
    ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.superficieNum = superficieNum;
        this.poblacionNum = poblacionNum;
        this.categoria = categoria;
        this.atributo = atributo;
        this.urlImagen = urlImagen;
        this.altImagen = altImagen;
        this.caracteristicas = caracteristicas != null ? new ArrayList<>(caracteristicas) : new ArrayList<>();
        this.destacado = destacado != null ? destacado : false;
        this.oferta = oferta != null ? oferta : false;
        this.stock = stock != null ? stock : 1;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    public Double getSuperficieNum() { return superficieNum; }
    public void setSuperficieNum(Double superficieNum) { this.superficieNum = superficieNum; }

    public Long getPoblacionNum() { return poblacionNum; }
    public void setPoblacionNum(Long poblacionNum) { this.poblacionNum = poblacionNum; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getAtributo() { return atributo; }
    public void setAtributo(String atributo) { this.atributo = atributo; }

    public String getUrlImagen() { return urlImagen; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }

    public String getAltImagen() { return altImagen; }
    public void setAltImagen(String altImagen) { this.altImagen = altImagen; }

    public List<String> getCaracteristicas() { return caracteristicas; }
    public void setCaracteristicas(List<String> caracteristicas) {
        this.caracteristicas = caracteristicas != null ? caracteristicas : new ArrayList<>();
    }

    public Boolean getDestacado() { return destacado; }
    public void setDestacado(Boolean destacado) { this.destacado = destacado != null ? destacado : false; }

    public Boolean getOferta() { return oferta; }
    public void setOferta(Boolean oferta) { this.oferta = oferta != null ? oferta : false; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock != null ? stock : 1; }
}
