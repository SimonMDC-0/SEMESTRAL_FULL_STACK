package com.thy.backend.dto;

import java.util.List;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        Double precio,
        String precioFormateado,
        Double superficieNum,
        String superficie,
        Long poblacionNum,
        String poblacion,
        String categoria,
        String atributo,
        String urlImagen,
        String altImagen,
        List<String> caracteristicas,
        Boolean destacado,
        Boolean oferta,
        Integer stock
) {}
