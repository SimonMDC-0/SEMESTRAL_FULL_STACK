package com.thy.backend.dto;

import java.util.List;

public record AuthResponse(
        String token,
        String nombre,
        String apellido,
        String correo,
        List<String> roles
) {}
