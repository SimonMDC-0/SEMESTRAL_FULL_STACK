package com.thy.backend.dto;

public record LoginRequest(
        String correo,
        String password
) {}
