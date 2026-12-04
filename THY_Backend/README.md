# THY_Backend - The World Is Yours (TWY)

Backend oficial en **Java 21 + Spring Boot 4 + PostgreSQL (Docker) + Spring Security (JWT y Roles)**.

## 1. Puertos y Credenciales (Estándar Laboratorio)

| Servicio | Puerto | URL / Detalle |
| --- | --- | --- |
| **PostgreSQL (Docker)** | `5433:5432` | BD: `thy_db` • Usuario: `postgres_admin` • Clave: `admin123` |
| **Backend Spring Boot** | `4040` | `http://localhost:4040` |
| **Swagger UI** | `4040` | `http://localhost:4040/swagger-ui/index.html` |
| **Frontend React (Vite)** | `5173` | `http://localhost:5173` |

## 2. Usuario Administrador Inicial

Al arrancar el backend, `DataInitializer` crea automáticamente los roles `ROLE_CLIENTE` y `ROLE_ADMIN`, los 8 territorios iniciales, los 6 artículos de blog, las 4 transacciones iniciales y el usuario administrador:

- **Correo:** `admin@twy.cl`
- **Contraseña:** `admin123`
- **Rol:** `ROLE_ADMIN`

## 3. Cómo levantar el proyecto

1. **Levantar PostgreSQL con Docker Compose:**
   ```powershell
   docker compose up -d
   docker ps
   ```
2. **Arrancar el Backend Spring Boot:**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. **Arrancar el Frontend (`../THY_REACT`):**
   ```powershell
   npm run dev
   ```

## 4. Respaldo y Traslado Docker / PostgreSQL (Según Guía)

### En equipo de origen (generar `backup.sql` limpio en UTF-8):
```powershell
docker exec thy_postgres_db pg_dump -U postgres_admin -d thy_db -f /tmp/backup.sql
docker cp thy_postgres_db:/tmp/backup.sql ./backup.sql
```

### En equipo destino (restaurar tablas y datos):
```powershell
docker compose up -d
docker cp ./backup.sql thy_postgres_db:/tmp/backup.sql
docker exec thy_postgres_db psql -U postgres_admin -d thy_db -f /tmp/backup.sql
```

### Modo Offline (si el equipo destino no tiene acceso a Docker Hub):
```powershell
# Origen:
docker save -o postgres15.tar postgres:15-alpine

# Destino:
docker load -i postgres15.tar
docker compose up -d
```
