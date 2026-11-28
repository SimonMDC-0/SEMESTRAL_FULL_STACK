package com.thy.backend;

import com.thy.backend.dto.ActualizarEstadoOrdenRequest;
import com.thy.backend.dto.AuthResponse;
import com.thy.backend.dto.LoginRequest;
import com.thy.backend.dto.OrdenItemRequest;
import com.thy.backend.dto.OrdenRequest;
import com.thy.backend.dto.OrdenResponse;
import com.thy.backend.dto.ProductoRequest;
import com.thy.backend.dto.ProductoResponse;
import com.thy.backend.dto.RegisterRequest;
import com.thy.backend.dto.UsuarioResponse;
import com.thy.backend.dto.UsuarioUpdateRequest;
import com.thy.backend.model.EstadoOrden;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ThyReactApiIntegrationTests {

    @LocalServerPort
    private int port;

    private RestClient client;

    @BeforeEach
    void setUp() {
        // JdkClientHttpRequestFactory habilita PATCH y metodos HTTP estandar en RestClient
        this.client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .requestFactory(new JdkClientHttpRequestFactory())
                .build();
    }

    private String loginAndGetToken(String correo, String password) {
        AuthResponse res = client.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new LoginRequest(correo, password))
                .retrieve()
                .body(AuthResponse.class);
        assertNotNull(res);
        assertNotNull(res.token());
        return res.token();
    }

    @Test
    void publicProductosSeededAndProtectedRoutesRequireAuth() {
        ResponseEntity<ProductoResponse[]> productosRes = client.get()
                .uri("/api/productos")
                .retrieve()
                .toEntity(ProductoResponse[].class);

        assertEquals(HttpStatus.OK, productosRes.getStatusCode());
        assertNotNull(productosRes.getBody());
        assertTrue(productosRes.getBody().length >= 8, "Debe haber al menos 8 territorios iniciales");

        // Sin token, listar ordenes debe ser rechazado (401/403)
        HttpClientErrorException ex = assertThrows(HttpClientErrorException.class, () ->
                client.get().uri("/api/ordenes").retrieve().toBodilessEntity()
        );
        assertTrue(
                ex.getStatusCode() == HttpStatus.FORBIDDEN || ex.getStatusCode() == HttpStatus.UNAUTHORIZED,
                "Ruta protegida sin token debe retornar 401 o 403"
        );
    }

    @Test
    void authRegisterLoginAndProductoRoleSecurity() {
        // 1. Registro publico como cliente
        RegisterRequest regReq = new RegisterRequest(
                "Ana",
                "Torres",
                "ana.torres@test.cl",
                "19123456-7",
                "+56 9 8888 7777",
                "secreta123"
        );
        ResponseEntity<AuthResponse> regRes = client.post()
                .uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(regReq)
                .retrieve()
                .toEntity(AuthResponse.class);

        assertEquals(HttpStatus.CREATED, regRes.getStatusCode());
        assertNotNull(regRes.getBody());
        assertTrue(regRes.getBody().roles().contains("ROLE_CLIENTE"));
        String clientToken = regRes.getBody().token();

        // 2. Registro duplicado devuelve 400
        HttpClientErrorException dupEx = assertThrows(HttpClientErrorException.class, () ->
                client.post()
                        .uri("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(regReq)
                        .retrieve()
                        .toBodilessEntity()
        );
        assertEquals(HttpStatus.BAD_REQUEST, dupEx.getStatusCode());

        // 3. Cliente NO puede crear productos (403 Forbidden)
        ProductoRequest prodReq = new ProductoRequest(
                "Archipielago Test",
                "Territorio de prueba",
                7500000.0,
                1200.0,
                45000L,
                "Insular",
                "Exclusivo",
                "/img/world.png",
                "Archipielago Test",
                List.of("Clima templado", "Alta privacidad"),
                false,
                true,
                5
        );
        HttpClientErrorException forbiddenEx = assertThrows(HttpClientErrorException.class, () ->
                client.post()
                        .uri("/api/productos")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(prodReq)
                        .retrieve()
                        .toBodilessEntity()
        );
        assertEquals(HttpStatus.FORBIDDEN, forbiddenEx.getStatusCode());

        // 4. Admin SI puede crear, actualizar y eliminar productos
        String adminToken = loginAndGetToken("admin@thy.cl", "admin123");

        ResponseEntity<ProductoResponse> createdRes = client.post()
                .uri("/api/productos")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(prodReq)
                .retrieve()
                .toEntity(ProductoResponse.class);

        assertEquals(HttpStatus.CREATED, createdRes.getStatusCode());
        assertNotNull(createdRes.getBody());
        Long prodId = createdRes.getBody().id();
        assertEquals("Archipielago Test", createdRes.getBody().nombre());

        ProductoRequest updateReq = new ProductoRequest(
                "Archipielago Actualizado",
                "Descripcion actualizada",
                8000000.0,
                1250.0,
                46000L,
                "Insular",
                "Alta Plusvalia",
                "/img/world.png",
                "Archipielago Actualizado",
                List.of("Clima templado"),
                true,
                false,
                8
        );
        ResponseEntity<ProductoResponse> updatedRes = client.put()
                .uri("/api/productos/" + prodId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(updateReq)
                .retrieve()
                .toEntity(ProductoResponse.class);

        assertEquals(HttpStatus.OK, updatedRes.getStatusCode());
        assertEquals("Archipielago Actualizado", updatedRes.getBody().nombre());

        ResponseEntity<Void> delRes = client.delete()
                .uri("/api/productos/" + prodId)
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .toBodilessEntity();
        assertEquals(HttpStatus.NO_CONTENT, delRes.getStatusCode());
    }

    @Test
    void usuariosEndpointsProfileAndAdminAccess() {
        String clientToken = loginAndGetToken("cliente@thy.cl", "cliente123");
        String adminToken = loginAndGetToken("admin@thy.cl", "admin123");

        // Cliente consulta su perfil
        UsuarioResponse me = client.get()
                .uri("/api/usuarios/me")
                .header("Authorization", "Bearer " + clientToken)
                .retrieve()
                .body(UsuarioResponse.class);
        assertNotNull(me);
        assertEquals("cliente@thy.cl", me.correo());

        // Cliente actualiza su perfil
        UsuarioResponse updatedMe = client.put()
                .uri("/api/usuarios/me")
                .header("Authorization", "Bearer " + clientToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new UsuarioUpdateRequest("Cliente", "Actualizado", "+56 9 9999 0000", null))
                .retrieve()
                .body(UsuarioResponse.class);
        assertNotNull(updatedMe);
        assertEquals("+56 9 9999 0000", updatedMe.telefono());

        // Cliente no puede listar todos los usuarios
        HttpClientErrorException forbiddenEx = assertThrows(HttpClientErrorException.class, () ->
                client.get()
                        .uri("/api/usuarios")
                        .header("Authorization", "Bearer " + clientToken)
                        .retrieve()
                        .toBodilessEntity()
        );
        assertEquals(HttpStatus.FORBIDDEN, forbiddenEx.getStatusCode());

        // Admin si puede listar todos los usuarios
        UsuarioResponse[] usuarios = client.get()
                .uri("/api/usuarios")
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .body(UsuarioResponse[].class);
        assertNotNull(usuarios);
        assertTrue(usuarios.length >= 2);
    }

    @Test
    void ordenesCompraFullLifecycle() {
        String clientToken = loginAndGetToken("cliente@thy.cl", "cliente123");
        String adminToken = loginAndGetToken("admin@thy.cl", "admin123");

        // Obtener un producto para comprar
        ProductoResponse[] productos = client.get()
                .uri("/api/productos")
                .retrieve()
                .body(ProductoResponse[].class);
        assertNotNull(productos);
        ProductoResponse target = productos[0];
        int stockInicial = target.stock();

        // Cliente crea orden de compra
        OrdenRequest ordenReq = new OrdenRequest(
                List.of(new OrdenItemRequest(target.id(), 2)),
                "Cliente Demo",
                "cliente@thy.cl",
                "+56 9 2222 2222",
                "Transferencia Bancaria Internacional"
        );
        ResponseEntity<OrdenResponse> createdOrdenRes = client.post()
                .uri("/api/ordenes")
                .header("Authorization", "Bearer " + clientToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ordenReq)
                .retrieve()
                .toEntity(OrdenResponse.class);

        assertEquals(HttpStatus.CREATED, createdOrdenRes.getStatusCode());
        OrdenResponse creada = createdOrdenRes.getBody();
        assertNotNull(creada);
        assertEquals(EstadoOrden.PENDIENTE, creada.estado());
        assertEquals(target.precio() * 2, creada.total());
        assertEquals(1, creada.detalles().size());

        // Verificar que el stock disminuyo
        ProductoResponse trasCompra = client.get()
                .uri("/api/productos/" + target.id())
                .retrieve()
                .body(ProductoResponse.class);
        assertNotNull(trasCompra);
        assertEquals(stockInicial - 2, trasCompra.stock());

        // Cliente ve sus propias ordenes
        OrdenResponse[] misOrdenes = client.get()
                .uri("/api/ordenes/mis-ordenes")
                .header("Authorization", "Bearer " + clientToken)
                .retrieve()
                .body(OrdenResponse[].class);
        assertNotNull(misOrdenes);
        assertTrue(misOrdenes.length >= 1);

        // Otro cliente NO puede ver la orden por ID
        AuthResponse otroCliente = client.post()
                .uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new RegisterRequest("Pedro", "Soto", "pedro.soto@test.cl", "18123456-9", null, "clave123"))
                .retrieve()
                .body(AuthResponse.class);
        assertNotNull(otroCliente);

        HttpClientErrorException accessEx = assertThrows(HttpClientErrorException.class, () ->
                client.get()
                        .uri("/api/ordenes/" + creada.id())
                        .header("Authorization", "Bearer " + otroCliente.token())
                        .retrieve()
                        .toBodilessEntity()
        );
        assertEquals(HttpStatus.FORBIDDEN, accessEx.getStatusCode());

        // Admin lista todas y actualiza estado a CANCELADO (restaura stock)
        OrdenResponse[] todas = client.get()
                .uri("/api/ordenes")
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .body(OrdenResponse[].class);
        assertNotNull(todas);
        assertTrue(todas.length >= 1);

        OrdenResponse cancelada = client.patch()
                .uri("/api/ordenes/" + creada.id() + "/estado")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ActualizarEstadoOrdenRequest(EstadoOrden.CANCELADO))
                .retrieve()
                .body(OrdenResponse.class);
        assertNotNull(cancelada);
        assertEquals(EstadoOrden.CANCELADO, cancelada.estado());

        ProductoResponse trasCancelacion = client.get()
                .uri("/api/productos/" + target.id())
                .retrieve()
                .body(ProductoResponse.class);
        assertNotNull(trasCancelacion);
        assertEquals(stockInicial, trasCancelacion.stock());

        // Admin elimina orden de prueba
        ResponseEntity<Void> delOrden = client.delete()
                .uri("/api/ordenes/" + creada.id())
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .toBodilessEntity();
        assertEquals(HttpStatus.NO_CONTENT, delOrden.getStatusCode());
    }
}
