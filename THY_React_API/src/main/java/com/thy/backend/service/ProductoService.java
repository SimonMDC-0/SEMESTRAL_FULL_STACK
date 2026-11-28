package com.thy.backend.service;

import com.thy.backend.dto.ProductoRequest;
import com.thy.backend.dto.ProductoResponse;
import com.thy.backend.exception.ResourceNotFoundException;
import com.thy.backend.model.Producto;
import com.thy.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<ProductoResponse> obtenerTodos(String buscar, Boolean destacado, Boolean oferta) {
        List<Producto> productos;
        if (buscar != null && !buscar.isBlank()) {
            productos = productoRepository.findByNombreContainingIgnoreCase(buscar.trim());
        } else if (Boolean.TRUE.equals(destacado)) {
            productos = productoRepository.findByDestacadoTrue();
        } else if (Boolean.TRUE.equals(oferta)) {
            productos = productoRepository.findByOfertaTrue();
        } else {
            productos = productoRepository.findAll();
        }
        return productos.stream().map(this::toResponse).toList();
    }

    public ProductoResponse obtenerPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        return toResponse(producto);
    }

    @Transactional
    public ProductoResponse guardar(ProductoRequest request) {
        Producto producto = new Producto(
                request.nombre().trim(),
                request.descripcion() != null ? request.descripcion().trim() : "",
                request.precio(),
                request.superficieNum(),
                request.poblacionNum(),
                request.categoria() != null && !request.categoria().isBlank() ? request.categoria().trim() : "Territorio Soberano",
                request.atributo() != null && !request.atributo().isBlank() ? request.atributo().trim() : "Exclusivo",
                request.urlImagen().trim(),
                request.altImagen() != null && !request.altImagen().isBlank() ? request.altImagen().trim() : request.nombre().trim(),
                request.caracteristicas() != null ? new ArrayList<>(request.caracteristicas()) : new ArrayList<>(),
                request.destacado() != null ? request.destacado() : false,
                request.oferta() != null ? request.oferta() : false,
                request.stock() != null ? request.stock() : 10
        );
        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));

        producto.setNombre(request.nombre().trim());
        if (request.descripcion() != null) {
            producto.setDescripcion(request.descripcion().trim());
        }
        producto.setPrecio(request.precio());
        if (request.superficieNum() != null) {
            producto.setSuperficieNum(request.superficieNum());
        }
        if (request.poblacionNum() != null) {
            producto.setPoblacionNum(request.poblacionNum());
        }
        if (request.categoria() != null && !request.categoria().isBlank()) {
            producto.setCategoria(request.categoria().trim());
        }
        if (request.atributo() != null && !request.atributo().isBlank()) {
            producto.setAtributo(request.atributo().trim());
        }
        producto.setUrlImagen(request.urlImagen().trim());
        if (request.altImagen() != null && !request.altImagen().isBlank()) {
            producto.setAltImagen(request.altImagen().trim());
        }
        if (request.caracteristicas() != null) {
            producto.setCaracteristicas(new ArrayList<>(request.caracteristicas()));
        }
        if (request.destacado() != null) {
            producto.setDestacado(request.destacado());
        }
        if (request.oferta() != null) {
            producto.setOferta(request.oferta());
        }
        if (request.stock() != null) {
            producto.setStock(request.stock());
        }

        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto no encontrado con id: " + id);
        }
        productoRepository.deleteById(id);
    }

    public ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                formatearPrecio(p.getPrecio()),
                p.getSuperficieNum(),
                formatearSuperficie(p.getSuperficieNum()),
                p.getPoblacionNum(),
                formatearPoblacion(p.getPoblacionNum()),
                p.getCategoria(),
                p.getAtributo(),
                p.getUrlImagen(),
                p.getAltImagen(),
                p.getCaracteristicas() != null ? List.copyOf(p.getCaracteristicas()) : List.of(),
                p.getDestacado(),
                p.getOferta(),
                p.getStock()
        );
    }

    public static String formatearPrecio(Double precio) {
        if (precio == null) return "$0";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        return "$" + nf.format(precio);
    }

    private static String formatearSuperficie(Double sup) {
        if (sup == null) return "N/A";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(2);
        return nf.format(sup) + " km²";
    }

    private static String formatearPoblacion(Long pob) {
        if (pob == null) return "N/A";
        if (pob >= 1_000_000) {
            return String.format(Locale.US, "%.1fM hab.", pob / 1_000_000.0);
        }
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        return nf.format(pob) + " hab.";
    }
}
