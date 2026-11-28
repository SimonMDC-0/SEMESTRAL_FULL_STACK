package com.thy.backend.service;

import com.thy.backend.dto.DetalleOrdenResponse;
import com.thy.backend.dto.OrdenItemRequest;
import com.thy.backend.dto.OrdenRequest;
import com.thy.backend.dto.OrdenResponse;
import com.thy.backend.exception.ResourceNotFoundException;
import com.thy.backend.model.DetalleOrden;
import com.thy.backend.model.EstadoOrden;
import com.thy.backend.model.Orden;
import com.thy.backend.model.Producto;
import com.thy.backend.model.Usuario;
import com.thy.backend.repository.OrdenRepository;
import com.thy.backend.repository.ProductoRepository;
import com.thy.backend.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public OrdenService(
            OrdenRepository ordenRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.ordenRepository = ordenRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public OrdenResponse crearOrden(String correoUsuario, OrdenRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + correoUsuario));

        Orden orden = new Orden();
        orden.setCodigo("#TR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        orden.setUsuario(usuario);
        orden.setCompradorNombre(
                request.compradorNombre() != null && !request.compradorNombre().isBlank()
                        ? request.compradorNombre().trim()
                        : usuario.getNombre()
        );
        orden.setCompradorEmail(
                request.compradorEmail() != null && !request.compradorEmail().isBlank()
                        ? request.compradorEmail().trim()
                        : usuario.getCorreo()
        );
        orden.setCompradorTelefono(
                request.compradorTelefono() != null && !request.compradorTelefono().isBlank()
                        ? request.compradorTelefono().trim()
                        : usuario.getTelefono()
        );
        orden.setMetodoPago(request.metodoPago().trim());
        orden.setEstado(EstadoOrden.PENDIENTE);

        double total = 0.0;
        for (OrdenItemRequest item : request.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + item.productoId()));

            if (producto.getStock() < item.cantidad()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para " + producto.getNombre() + ". Disponible: " + producto.getStock()
                );
            }

            producto.setStock(producto.getStock() - item.cantidad());
            productoRepository.save(producto);

            DetalleOrden detalle = new DetalleOrden(producto, item.cantidad(), producto.getPrecio());
            orden.addDetalle(detalle);
            total += detalle.getSubtotal();
        }

        orden.setTotal(total);
        Orden guardada = ordenRepository.save(orden);
        return toResponse(guardada);
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> obtenerMisOrdenes(String correoUsuario) {
        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + correoUsuario));

        return ordenRepository.findByUsuarioIdOrderByFechaDesc(usuario.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> obtenerTodas() {
        return ordenRepository.findAllByOrderByFechaDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtenerPorId(Long id, String correoUsuario, boolean esAdmin) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con id: " + id));

        if (!esAdmin && !orden.getUsuario().getCorreo().equals(correoUsuario)) {
            throw new AccessDeniedException("No tienes permiso para acceder a esta orden.");
        }
        return toResponse(orden);
    }

    @Transactional
    public OrdenResponse actualizarEstado(Long id, EstadoOrden nuevoEstado) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con id: " + id));

        EstadoOrden estadoAnterior = orden.getEstado();
        if (estadoAnterior != EstadoOrden.CANCELADO && nuevoEstado == EstadoOrden.CANCELADO) {
            for (DetalleOrden detalle : orden.getDetalles()) {
                Producto producto = detalle.getProducto();
                producto.setStock(producto.getStock() + detalle.getCantidad());
                productoRepository.save(producto);
            }
        }

        orden.setEstado(nuevoEstado);
        return toResponse(ordenRepository.save(orden));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!ordenRepository.existsById(id)) {
            throw new ResourceNotFoundException("Orden no encontrada con id: " + id);
        }
        ordenRepository.deleteById(id);
    }

    private OrdenResponse toResponse(Orden orden) {
        List<DetalleOrdenResponse> detallesDto = orden.getDetalles().stream()
                .map(d -> new DetalleOrdenResponse(
                        d.getProducto().getId(),
                        d.getProducto().getNombre(),
                        d.getProducto().getUrlImagen(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()
                ))
                .toList();

        return new OrdenResponse(
                orden.getId(),
                orden.getCodigo(),
                orden.getUsuario().getId(),
                orden.getCompradorNombre(),
                orden.getCompradorEmail(),
                orden.getCompradorTelefono(),
                orden.getMetodoPago(),
                orden.getFecha(),
                orden.getTotal(),
                ProductoService.formatearPrecio(orden.getTotal()),
                orden.getEstado(),
                detallesDto
        );
    }
}
