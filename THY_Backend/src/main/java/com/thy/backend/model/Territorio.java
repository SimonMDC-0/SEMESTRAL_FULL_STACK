package com.thy.backend.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "territorios")
public class Territorio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String superficie;

    @Column(nullable = false)
    private Double superficieNum;

    private String poblacion;

    @Column(nullable = false)
    private Long poblacionNum;

    private String precio;

    @Column(nullable = false)
    private Double precioNum;

    private String categoria;

    private String atributo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String imagen;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "territorio_caracteristicas", joinColumns = @JoinColumn(name = "territorio_id"))
    @Column(name = "caracteristica", columnDefinition = "TEXT")
    private List<String> caracteristicas = new ArrayList<>();

    private Boolean destacado = false;

    private Boolean oferta = false;

    public Territorio() {}

    public Territorio(
            String nombre,
            String superficie,
            Double superficieNum,
            String poblacion,
            Long poblacionNum,
            String precio,
            Double precioNum,
            String categoria,
            String atributo,
            String imagen,
            String descripcion,
            List<String> caracteristicas,
            Boolean destacado,
            Boolean oferta
    ) {
        this.nombre = nombre;
        this.superficie = superficie;
        this.superficieNum = superficieNum;
        this.poblacion = poblacion;
        this.poblacionNum = poblacionNum;
        this.precio = precio;
        this.precioNum = precioNum;
        this.categoria = categoria;
        this.atributo = atributo;
        this.imagen = imagen;
        this.descripcion = descripcion;
        if (caracteristicas != null) {
            this.caracteristicas = new ArrayList<>(caracteristicas);
        }
        this.destacado = destacado != null ? destacado : false;
        this.oferta = oferta != null ? oferta : false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getSuperficie() { return superficie; }
    public void setSuperficie(String superficie) { this.superficie = superficie; }

    public Double getSuperficieNum() { return superficieNum; }
    public void setSuperficieNum(Double superficieNum) { this.superficieNum = superficieNum; }

    public String getPoblacion() { return poblacion; }
    public void setPoblacion(String poblacion) { this.poblacion = poblacion; }

    public Long getPoblacionNum() { return poblacionNum; }
    public void setPoblacionNum(Long poblacionNum) { this.poblacionNum = poblacionNum; }

    public String getPrecio() { return precio; }
    public void setPrecio(String precio) { this.precio = precio; }

    public Double getPrecioNum() { return precioNum; }
    public void setPrecioNum(Double precioNum) { this.precioNum = precioNum; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getAtributo() { return atributo; }
    public void setAtributo(String atributo) { this.atributo = atributo; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public List<String> getCaracteristicas() { return caracteristicas; }
    public void setCaracteristicas(List<String> caracteristicas) {
        this.caracteristicas = caracteristicas != null ? caracteristicas : new ArrayList<>();
    }

    public Boolean getDestacado() { return destacado; }
    public void setDestacado(Boolean destacado) { this.destacado = destacado; }

    public Boolean getOferta() { return oferta; }
    public void setOferta(Boolean oferta) { this.oferta = oferta; }
}
