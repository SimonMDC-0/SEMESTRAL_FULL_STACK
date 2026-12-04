package com.thy.backend.service;

import com.thy.backend.model.ArticuloBlog;
import com.thy.backend.repository.ArticuloBlogRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ArticuloBlogService {

    private final ArticuloBlogRepository articuloBlogRepository;

    public ArticuloBlogService(ArticuloBlogRepository articuloBlogRepository) {
        this.articuloBlogRepository = articuloBlogRepository;
    }

    public List<ArticuloBlog> obtenerTodos() {
        return articuloBlogRepository.findAll();
    }

    public ArticuloBlog guardar(ArticuloBlog articulo) {
        if (articulo == null || articulo.getTitulo() == null || articulo.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El titulo del articulo es obligatorio.");
        }
        return articuloBlogRepository.save(articulo);
    }

    public void eliminar(Long id) {
        if (!articuloBlogRepository.existsById(id)) {
            throw new NoSuchElementException("Articulo no encontrado con id: " + id);
        }
        articuloBlogRepository.deleteById(id);
    }
}
