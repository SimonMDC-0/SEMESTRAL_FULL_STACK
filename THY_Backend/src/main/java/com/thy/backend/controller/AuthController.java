package com.thy.backend.controller;

import com.thy.backend.dto.AuthResponse;
import com.thy.backend.dto.LoginRequest;
import com.thy.backend.dto.RegisterRequest;
import com.thy.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST publico para registro e inicio de sesion con JWT.
 * Es llamado desde las pantallas RegistrarUsuario.tsx, IniciarSesion.tsx y AdminLayout.tsx del frontend.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion", description = "Endpoints publicos para registro de clientes e inicio de sesion con token JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Registra un usuario nuevo en PostgreSQL con rol ROLE_CLIENTE y devuelve su token JWT */
    @PostMapping("/register")
    @Operation(
            summary = "Registrar nuevo cliente",
            description = "Crea un nuevo usuario en la tabla 'usuarios' con contrasena cifrada BCrypt, le asigna 'ROLE_CLIENTE' y retorna el token JWT."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "201 Created: SE REGISTRO EL NUEVO CLIENTE en PostgreSQL con rol ROLE_CLIENTE y se genero su token JWT."),
            @ApiResponse(responseCode = "400", description = "400 Bad Request: Datos invalidos (el correo o RUT ya estan registrados, faltan campos obligatorios o contrasena menor a 6 caracteres).")
    })
    public ResponseEntity<AuthResponse> registrar(@RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    /** Valida correo y contrasena contra PostgreSQL y devuelve el token JWT junto con los roles */
    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesion",
            description = "Autentica al usuario mediante correo y contrasena en PostgreSQL y genera un token Bearer JWT."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "200 OK: INICIO DE SESION EXITOSO. Credenciales correctas, se devuelve el token JWT, nombre, correo y roles del usuario."),
            @ApiResponse(responseCode = "400", description = "400 Bad Request: Faltan correo o contrasena en el cuerpo de la peticion."),
            @ApiResponse(responseCode = "401", description = "401 Unauthorized: Correo o contrasena incorrectos.")
    })
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
