package com.thy.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "articulos_blog")
public class ArticuloBlog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String resumen;

    @Column(nullable = false)
    private String categoria; // nuevo | oferta | mercado | temporada

    @Column(nullable = false)
    private String categoriaEtiqueta;

    @Column(nullable = false)
    private String fecha;

    @Column(nullable = false)
    private String imagen;

    public ArticuloBlog() {}

    public ArticuloBlog(String titulo, String resumen, String categoria, String categoriaEtiqueta, String fecha, String imagen) {
        this.titulo = titulo;
        this.resumen = resumen;
        this.categoria = categoria;
        this.categoriaEtiqueta = categoriaEtiqueta;
        this.fecha = fecha;
        this.imagen = imagen;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getResumen() { return resumen; }
    public void setResumen(String resumen) { this.resumen = resumen; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getCategoriaEtiqueta() { return categoriaEtiqueta; }
    public void setCategoriaEtiqueta(String categoriaEtiqueta) { this.categoriaEtiqueta = categoriaEtiqueta; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
}
