package com.thy.backend.dto;

public record RegisterRequest(
        String nombre,
        String apellido,
        String correo,
        String rut,
        String telefono,
        String password
) {}
