package com.thy.backend.service;

import com.thy.backend.model.MensajeContacto;
import com.thy.backend.repository.MensajeContactoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Servicio de negocio para gestionar los mensajes enviados desde el formulario de Contacto.
 */
@Service
public class MensajeContactoService {

    private final MensajeContactoRepository mensajeContactoRepository;

    public MensajeContactoService(MensajeContactoRepository mensajeContactoRepository) {
        this.mensajeContactoRepository = mensajeContactoRepository;
    }

    /** Valida los campos obligatorios y guarda el mensaje en PostgreSQL */
    public MensajeContacto guardar(MensajeContacto mensaje) {
        if (mensaje == null) {
            throw new IllegalArgumentException("El mensaje no puede ser nulo.");
        }
        if (mensaje.getNombre() == null || mensaje.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (mensaje.getEmail() == null || mensaje.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electronico es obligatorio.");
        }
        if (mensaje.getAsunto() == null || mensaje.getAsunto().trim().isEmpty()) {
            throw new IllegalArgumentException("El asunto es obligatorio.");
        }
        if (mensaje.getMensaje() == null || mensaje.getMensaje().trim().isEmpty()) {
            throw new IllegalArgumentException("El mensaje es obligatorio.");
        }
        return mensajeContactoRepository.save(mensaje);
    }

    /** Lista todos los mensajes recibidos ordenados del mas reciente al mas antiguo */
    public List<MensajeContacto> obtenerTodos() {
        return mensajeContactoRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    /** Elimina un mensaje por ID o lanza 404 si no existe */
    public void eliminar(Long id) {
        if (!mensajeContactoRepository.existsById(id)) {
            throw new NoSuchElementException("Mensaje de contacto no encontrado con id: " + id);
        }
        mensajeContactoRepository.deleteById(id);
    }
}
