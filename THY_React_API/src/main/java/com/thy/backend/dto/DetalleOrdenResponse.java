package com.thy.backend.dto;

public record DetalleOrdenResponse(
        Long productoId,
        String productoNombre,
        String urlImagen,
        Integer cantidad,
        Double precioUnitario,
        Double subtotal
) {}
