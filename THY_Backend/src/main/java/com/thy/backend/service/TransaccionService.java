package com.thy.backend.service;

import com.thy.backend.model.Transaccion;
import com.thy.backend.repository.TransaccionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;

    public TransaccionService(TransaccionRepository transaccionRepository) {
        this.transaccionRepository = transaccionRepository;
    }

    public List<Transaccion> obtenerTodas() {
        return transaccionRepository.findAllByOrderByDbIdDesc();
    }

    public Transaccion crear(Transaccion transaccion) {
        if (transaccion == null) {
            throw new IllegalArgumentException("La transaccion no puede ser nula.");
        }
        if (transaccion.getTerritorio() == null || transaccion.getTerritorio().trim().isEmpty()) {
            throw new IllegalArgumentException("El territorio es obligatorio.");
        }
        if (transaccion.getComprador() == null || transaccion.getComprador().trim().isEmpty()) {
            throw new IllegalArgumentException("El comprador es obligatorio.");
        }
        if (transaccion.getMonto() == null || transaccion.getMonto().trim().isEmpty()) {
            throw new IllegalArgumentException("El monto es obligatorio.");
        }

        if (transaccion.getId() == null || transaccion.getId().trim().isEmpty()) {
            long suffix = System.currentTimeMillis() % 10000;
            transaccion.setId("#TR-" + suffix);
        }
        if (transaccion.getFecha() == null || transaccion.getFecha().trim().isEmpty()) {
            transaccion.setFecha(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
        if (transaccion.getEstado() == null || transaccion.getEstado().trim().isEmpty()) {
            transaccion.setEstado("Pendiente");
        }

        return transaccionRepository.save(transaccion);
    }

    public Transaccion actualizarEstado(String codigo, String nuevoEstado) {
        Transaccion tx = transaccionRepository.buscarPorCodigo(codigo)
                .orElseThrow(() -> new NoSuchElementException("Transaccion no encontrada: " + codigo));
        tx.setEstado(nuevoEstado);
        return transaccionRepository.save(tx);
    }

    @Transactional
    public void eliminarPorCodigo(String codigo) {
        Transaccion tx = transaccionRepository.buscarPorCodigo(codigo)
                .orElseThrow(() -> new NoSuchElementException("Transaccion no encontrada: " + codigo));
        transaccionRepository.delete(tx);
    }

    @Transactional
    public void eliminarTodas() {
        transaccionRepository.deleteAll();
    }
}
