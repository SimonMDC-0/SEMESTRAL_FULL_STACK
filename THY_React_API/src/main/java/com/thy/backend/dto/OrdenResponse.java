package com.thy.backend.dto;

import com.thy.backend.model.EstadoOrden;
import java.time.LocalDateTime;
import java.util.List;

public record OrdenResponse(
        Long id,
        String codigo,
        Long usuarioId,
        String compradorNombre,
        String compradorEmail,
        String compradorTelefono,
        String metodoPago,
        LocalDateTime fecha,
        Double total,
        String totalFormateado,
        EstadoOrden estado,
        List<DetalleOrdenResponse> detalles
) {}
