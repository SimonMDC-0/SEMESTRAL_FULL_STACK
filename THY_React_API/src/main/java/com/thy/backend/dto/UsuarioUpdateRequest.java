package com.thy.backend.dto;

import jakarta.validation.constraints.Size;

public record UsuarioUpdateRequest(
        String nombre,
        String apellido,
        String telefono,
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password
) {}
