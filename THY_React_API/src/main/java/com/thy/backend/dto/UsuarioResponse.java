package com.thy.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record UsuarioResponse(
        Long id,
        String nombre,
        String apellido,
        String correo,
        String rut,
        String telefono,
        LocalDateTime fechaRegistro,
        List<String> roles
) {}
