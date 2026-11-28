package com.thy.backend.dto;

import com.thy.backend.model.EstadoOrden;
import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoOrdenRequest(
        @NotNull(message = "El estado de la orden es obligatorio")
        EstadoOrden estado
) {}
