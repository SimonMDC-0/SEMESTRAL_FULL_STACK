# THY_React_API

Backend REST API construido con **Spring Boot 4.1.3**, **Java 21**, **PostgreSQL**, **Spring Security + JWT (JJWT 0.13.0)** y **Swagger OpenAPI**, siguiendo la estructura de `BackendsS04-master` y `Kit Seguridad`.

## Arquitectura del Proyecto

```text
THY_React_API/
├── docker-compose.yml              # PostgreSQL 15 en puerto 5433
├── pom.xml                         # Dependencias Web, JPA, Security, JWT, Validation, Swagger
└── src/main/java/com/thy/backend/
    ├── BackendApplication.java     # Clase principal Spring Boot
    ├── config/
    │   ├── DataInitializer.java    # Roles, usuarios iniciales y 8 territorios semilla
    │   └── OpenApiConfig.java      # Configuracion Swagger con Bearer JWT (Authorize)
    ├── controller/
    │   ├── AuthController.java     # /api/auth (register, login)
    │   ├── ProductoController.java # /api/productos (CRUD territorios)
    │   ├── UsuarioController.java  # /api/usuarios (perfil /me y gestion ADMIN)
    │   └── OrdenController.java    # /api/ordenes (compras, mis-ordenes y gestion ADMIN)
    ├── dto/                        # Records DTO para requests y responses seguros
    ├── exception/                  # ResourceNotFoundException y GlobalExceptionHandler
    ├── model/                      # Rol, Usuario, Producto, Orden, DetalleOrden, EstadoOrden
    ├── repository/                 # Repositorios Spring Data JPA
    ├── security/                   # CustomUserDetailsService, JwtService, Filter, SecurityConfig
    └── service/                    # Logica de negocio de Auth, Productos, Usuarios y Ordenes
```

## Credenciales Iniciales (creadas automáticamente)

| Rol | Correo | Contraseña |
| :--- | :--- | :--- |
| `ROLE_ADMIN` | `admin@thy.cl` | `admin123` |
| `ROLE_CLIENTE` | `cliente@thy.cl` | `cliente123` |

## Cómo ejecutar

### 1. Levantar PostgreSQL con Docker
```bash
docker compose up -d
```
La base de datos quedará escuchando en `localhost:5433` (`thy_db`, usuario `postgres_admin`, clave `admin123`).

### 2. Iniciar la API Spring Boot
En Windows:
```powershell
.\mvnw.cmd spring-boot:run
```
En Linux/Mac:
```bash
./mvnw spring-boot:run
```

El servidor iniciará en `http://localhost:4040`.

### 3. Probar con Swagger UI
Abre en tu navegador:
* `http://localhost:4040/swagger-ui/index.html`

Para endpoints protegidos:
1. Ejecuta `POST /api/auth/login` con `admin@thy.cl` / `admin123` (o registra un cliente).
2. Copia el campo `token` (sin comillas).
3. Haz clic en el botón **Authorize** arriba a la derecha y pega solo el token.

## Endpoints Principales

### Autenticación (`/api/auth`)
* `POST /api/auth/register` — Registra un nuevo usuario (`ROLE_CLIENTE`) y devuelve JWT.
* `POST /api/auth/login` — Inicia sesión y devuelve JWT.

### API 1 — Productos / Territorios (`/api/productos`)
* `GET /api/productos` — Público. Lista todos (soporta `?buscar=`, `?destacado=true`, `?oferta=true`).
* `GET /api/productos/{id}` — Público. Detalle de un territorio.
* `POST /api/productos` — `ROLE_ADMIN`. Crea un territorio.
* `PUT /api/productos/{id}` — `ROLE_ADMIN`. Actualiza un territorio.
* `DELETE /api/productos/{id}` — `ROLE_ADMIN`. Elimina un territorio.

### API 2 — Usuarios (`/api/usuarios`)
* `GET /api/usuarios/me` — Autenticado. Perfil del usuario logueado.
* `PUT /api/usuarios/me` — Autenticado. Actualiza perfil propio.
* `GET /api/usuarios` — `ROLE_ADMIN`. Lista todos los usuarios.
* `GET /api/usuarios/{id}` — `ROLE_ADMIN`. Obtiene usuario por ID.
* `PUT /api/usuarios/{id}` — `ROLE_ADMIN`. Actualiza usuario por ID.
* `DELETE /api/usuarios/{id}` — `ROLE_ADMIN`. Elimina usuario sin órdenes asociadas.

### API 3 — Órdenes de Compra (`/api/ordenes`)
* `POST /api/ordenes` — Autenticado. Crea orden, valida y descuenta stock, y calcula total en el servidor.
* `GET /api/ordenes/mis-ordenes` — Autenticado. Historial del cliente logueado.
* `GET /api/ordenes` — `ROLE_ADMIN`. Todas las órdenes para el panel administrativo.
* `GET /api/ordenes/{id}` — Dueño de la orden o `ROLE_ADMIN`. Detalle de orden.
* `PATCH /api/ordenes/{id}/estado` — `ROLE_ADMIN`. Cambia estado (`PENDIENTE`, `COMPLETADO`, `CANCELADO`).
* `DELETE /api/ordenes/{id}` — `ROLE_ADMIN`. Elimina una orden.

## Ejecutar Pruebas Automatizadas
Las pruebas utilizan H2 en memoria (modo PostgreSQL), por lo que no requieren Docker activo:
```powershell
.\mvnw.cmd test
```
