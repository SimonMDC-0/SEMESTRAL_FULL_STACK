package com.thy.backend.service;

import com.thy.backend.model.MensajeContacto;
import com.thy.backend.repository.MensajeContactoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MensajeContactoService {

    private final MensajeContactoRepository mensajeContactoRepository;

    public MensajeContactoService(MensajeContactoRepository mensajeContactoRepository) {
        this.mensajeContactoRepository = mensajeContactoRepository;
    }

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

    public List<MensajeContacto> obtenerTodos() {
        return mensajeContactoRepository.findAll();
    }

    public void eliminar(Long id) {
        mensajeContactoRepository.deleteById(id);
    }
}
