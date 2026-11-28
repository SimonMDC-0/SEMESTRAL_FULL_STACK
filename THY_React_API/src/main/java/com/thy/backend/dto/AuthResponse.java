package com.thy.backend.dto;

import java.util.List;

public record AuthResponse(
        String token,
        Long id,
        String nombre,
        String correo,
        List<String> roles
) {}
