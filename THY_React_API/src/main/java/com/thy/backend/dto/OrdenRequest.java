package com.thy.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrdenRequest(
        @NotEmpty(message = "La orden debe contener al menos un producto")
        List<@Valid OrdenItemRequest> items,
        String compradorNombre,
        @Email(message = "El correo del comprador debe tener un formato válido")
        String compradorEmail,
        String compradorTelefono,
        @NotBlank(message = "El método de pago es obligatorio")
        String metodoPago
) {}
