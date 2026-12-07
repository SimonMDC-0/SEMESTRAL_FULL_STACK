package com.thy.backend.service;

import com.thy.backend.model.ArticuloBlog;
import com.thy.backend.repository.ArticuloBlogRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Servicio de negocio para gestionar los articulos del Blog TWY en PostgreSQL.
 */
@Service
public class ArticuloBlogService {

    private final ArticuloBlogRepository articuloBlogRepository;

    public ArticuloBlogService(ArticuloBlogRepository articuloBlogRepository) {
        this.articuloBlogRepository = articuloBlogRepository;
    }

    /** Lista todos los articulos publicados ordenados por ID ascendente */
    public List<ArticuloBlog> obtenerTodos() {
        return articuloBlogRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    /** Busca un articulo especifico por su ID */
    public ArticuloBlog obtenerPorId(Long id) {
        return articuloBlogRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Articulo no encontrado con id: " + id));
    }

    /** Valida los campos obligatorios y guarda un nuevo articulo */
    public ArticuloBlog guardar(ArticuloBlog articulo) {
        if (articulo == null || articulo.getTitulo() == null || articulo.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El titulo del articulo es obligatorio.");
        }
        if (articulo.getResumen() == null || articulo.getResumen().trim().isEmpty()) {
            throw new IllegalArgumentException("El resumen del articulo es obligatorio.");
        }
        if (articulo.getCategoria() == null || articulo.getCategoria().trim().isEmpty()) {
            articulo.setCategoria("mercado");
        }
        if (articulo.getCategoriaEtiqueta() == null || articulo.getCategoriaEtiqueta().trim().isEmpty()) {
            articulo.setCategoriaEtiqueta("Mercado");
        }
        if (articulo.getFecha() == null || articulo.getFecha().trim().isEmpty()) {
            articulo.setFecha("Hoy");
        }
        if (articulo.getImagen() == null || articulo.getImagen().trim().isEmpty()) {
            articulo.setImagen("/img/world.png");
        }
        return articuloBlogRepository.save(articulo);
    }

    /** Actualiza los datos de un articulo existente */
    public ArticuloBlog actualizar(Long id, ArticuloBlog nuevosDatos) {
        ArticuloBlog existente = obtenerPorId(id);

        if (nuevosDatos.getTitulo() != null && !nuevosDatos.getTitulo().trim().isEmpty()) {
            existente.setTitulo(nuevosDatos.getTitulo().trim());
        }
        if (nuevosDatos.getResumen() != null && !nuevosDatos.getResumen().trim().isEmpty()) {
            existente.setResumen(nuevosDatos.getResumen().trim());
        }
        if (nuevosDatos.getCategoria() != null && !nuevosDatos.getCategoria().trim().isEmpty()) {
            existente.setCategoria(nuevosDatos.getCategoria().trim());
        }
        if (nuevosDatos.getCategoriaEtiqueta() != null && !nuevosDatos.getCategoriaEtiqueta().trim().isEmpty()) {
            existente.setCategoriaEtiqueta(nuevosDatos.getCategoriaEtiqueta().trim());
        }
        if (nuevosDatos.getFecha() != null && !nuevosDatos.getFecha().trim().isEmpty()) {
            existente.setFecha(nuevosDatos.getFecha().trim());
        }
        if (nuevosDatos.getImagen() != null && !nuevosDatos.getImagen().trim().isEmpty()) {
            existente.setImagen(nuevosDatos.getImagen().trim());
        }

        return articuloBlogRepository.save(existente);
    }

    /** Elimina un articulo de PostgreSQL por su ID */
    public void eliminar(Long id) {
        if (!articuloBlogRepository.existsById(id)) {
            throw new NoSuchElementException("Articulo no encontrado con id: " + id);
        }
        articuloBlogRepository.deleteById(id);
    }
}
