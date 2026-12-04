package com.thy.backend.service;

import com.thy.backend.model.Territorio;
import com.thy.backend.repository.TerritorioRepository;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
public class TerritorioService {

    private final TerritorioRepository territorioRepository;

    public TerritorioService(TerritorioRepository territorioRepository) {
        this.territorioRepository = territorioRepository;
    }

    public List<Territorio> obtenerTodos() {
        return territorioRepository.findAll();
    }

    public Territorio obtenerPorId(Long id) {
        return territorioRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Territorio no encontrado con id: " + id));
    }

    public Territorio guardar(Territorio territorio) {
        if (territorio == null) {
            throw new IllegalArgumentException("El territorio no puede ser nulo.");
        }
        if (territorio.getNombre() == null || territorio.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del territorio es obligatorio.");
        }
        if (territorio.getPrecioNum() == null || territorio.getPrecioNum() <= 0) {
            throw new IllegalArgumentException("El precio del territorio debe ser positivo.");
        }
        if (territorio.getSuperficieNum() == null || territorio.getSuperficieNum() <= 0) {
            throw new IllegalArgumentException("La superficie del territorio debe ser positiva.");
        }
        if (territorio.getPoblacionNum() == null || territorio.getPoblacionNum() < 0) {
            territorio.setPoblacionNum(0L);
        }
        if (territorio.getImagen() == null || territorio.getImagen().trim().isEmpty()) {
            territorio.setImagen("/img/world.png");
        }
        if (territorio.getDescripcion() == null || territorio.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripcion del territorio es obligatoria.");
        }

        // Autocompletar campos formateados si no fueron enviados
        if (territorio.getSuperficie() == null || territorio.getSuperficie().trim().isEmpty()) {
            territorio.setSuperficie(formatNumber(territorio.getSuperficieNum()) + " km²");
        }
        if (territorio.getPoblacion() == null || territorio.getPoblacion().trim().isEmpty()) {
            territorio.setPoblacion(formatPoblacion(territorio.getPoblacionNum()));
        }
        if (territorio.getPrecio() == null || territorio.getPrecio().trim().isEmpty()) {
            territorio.setPrecio("$" + formatNumber(territorio.getPrecioNum()));
        }
        if (territorio.getCategoria() == null || territorio.getCategoria().trim().isEmpty()) {
            territorio.setCategoria("Territorio Soberano");
        }
        if (territorio.getAtributo() == null || territorio.getAtributo().trim().isEmpty()) {
            territorio.setAtributo("Exclusivo");
        }
        if (territorio.getDestacado() == null) {
            territorio.setDestacado(false);
        }
        if (territorio.getOferta() == null) {
            territorio.setOferta(false);
        }

        return territorioRepository.save(territorio);
    }

    public Territorio actualizar(Long id, Territorio nuevosDatos) {
        Territorio existente = obtenerPorId(id);

        if (nuevosDatos.getNombre() != null && !nuevosDatos.getNombre().trim().isEmpty()) {
            existente.setNombre(nuevosDatos.getNombre().trim());
        }
        if (nuevosDatos.getDescripcion() != null && !nuevosDatos.getDescripcion().trim().isEmpty()) {
            existente.setDescripcion(nuevosDatos.getDescripcion().trim());
        }
        if (nuevosDatos.getSuperficieNum() != null && nuevosDatos.getSuperficieNum() > 0) {
            existente.setSuperficieNum(nuevosDatos.getSuperficieNum());
            existente.setSuperficie(
                    nuevosDatos.getSuperficie() != null && !nuevosDatos.getSuperficie().isBlank()
                            ? nuevosDatos.getSuperficie()
                            : formatNumber(nuevosDatos.getSuperficieNum()) + " km²"
            );
        }
        if (nuevosDatos.getPoblacionNum() != null && nuevosDatos.getPoblacionNum() >= 0) {
            existente.setPoblacionNum(nuevosDatos.getPoblacionNum());
            existente.setPoblacion(
                    nuevosDatos.getPoblacion() != null && !nuevosDatos.getPoblacion().isBlank()
                            ? nuevosDatos.getPoblacion()
                            : formatPoblacion(nuevosDatos.getPoblacionNum())
            );
        }
        if (nuevosDatos.getPrecioNum() != null && nuevosDatos.getPrecioNum() > 0) {
            existente.setPrecioNum(nuevosDatos.getPrecioNum());
            existente.setPrecio(
                    nuevosDatos.getPrecio() != null && !nuevosDatos.getPrecio().isBlank()
                            ? nuevosDatos.getPrecio()
                            : "$" + formatNumber(nuevosDatos.getPrecioNum())
            );
        }
        if (nuevosDatos.getCategoria() != null && !nuevosDatos.getCategoria().trim().isEmpty()) {
            existente.setCategoria(nuevosDatos.getCategoria().trim());
        }
        if (nuevosDatos.getAtributo() != null && !nuevosDatos.getAtributo().trim().isEmpty()) {
            existente.setAtributo(nuevosDatos.getAtributo().trim());
        }
        if (nuevosDatos.getImagen() != null && !nuevosDatos.getImagen().trim().isEmpty()) {
            existente.setImagen(nuevosDatos.getImagen().trim());
        }
        if (nuevosDatos.getCaracteristicas() != null && !nuevosDatos.getCaracteristicas().isEmpty()) {
            existente.setCaracteristicas(nuevosDatos.getCaracteristicas());
        }
        if (nuevosDatos.getDestacado() != null) {
            existente.setDestacado(nuevosDatos.getDestacado());
        }
        if (nuevosDatos.getOferta() != null) {
            existente.setOferta(nuevosDatos.getOferta());
        }

        return territorioRepository.save(existente);
    }

    public void eliminar(Long id) {
        if (!territorioRepository.existsById(id)) {
            throw new NoSuchElementException("Territorio no encontrado con id: " + id);
        }
        territorioRepository.deleteById(id);
    }

    private String formatNumber(Double value) {
        NumberFormat nf = NumberFormat.getInstance(Locale.US);
        return nf.format(value);
    }

    private String formatPoblacion(Long pob) {
        if (pob >= 1_000_000) {
            return String.format(Locale.US, "%.1fM hab.", pob / 1_000_000.0);
        }
        return NumberFormat.getInstance(Locale.US).format(pob) + " hab.";
    }
}
