package com.telovendo.backend.dto;

public record LoginRequest(
        String correo,
        String password
) {}