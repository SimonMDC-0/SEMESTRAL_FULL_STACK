package com.thy.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record ProductoRequest(
        @NotBlank(message = "El nombre del producto es obligatorio")
        String nombre,
        String descripcion,
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a cero")
        Double precio,
        Double superficieNum,
        Long poblacionNum,
        String categoria,
        String atributo,
        @NotBlank(message = "La URL de imagen es obligatoria")
        String urlImagen,
        String altImagen,
        List<String> caracteristicas,
        Boolean destacado,
        Boolean oferta,
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock
) {}
