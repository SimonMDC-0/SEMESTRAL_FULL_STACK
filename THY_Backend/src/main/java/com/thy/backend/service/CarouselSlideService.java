package com.thy.backend.service;

import com.thy.backend.model.CarouselSlide;
import com.thy.backend.repository.CarouselSlideRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Servicio de negocio para gestionar las diapositivas del carrusel principal.
 */
@Service
public class CarouselSlideService {

    private final CarouselSlideRepository carouselSlideRepository;

    public CarouselSlideService(CarouselSlideRepository carouselSlideRepository) {
        this.carouselSlideRepository = carouselSlideRepository;
    }

    /** Devuelve todas las diapositivas ordenadas por su ID ascendente */
    public List<CarouselSlide> obtenerTodas() {
        return carouselSlideRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    /** Busca una diapositiva especifica por su ID o lanza 404 si no existe */
    public CarouselSlide obtenerPorId(Long id) {
        return carouselSlideRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Diapositiva no encontrada con id: " + id));
    }

    /** Valida y guarda una nueva diapositiva en PostgreSQL */
    public CarouselSlide guardar(CarouselSlide slide) {
        if (slide == null || slide.getTitle() == null || slide.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("El titulo de la diapositiva es obligatorio.");
        }
        if (slide.getDescription() == null || slide.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripcion de la diapositiva es obligatoria.");
        }
        if (slide.getButtonText() == null || slide.getButtonText().trim().isEmpty()) {
            slide.setButtonText("Ver productos");
        }
        if (slide.getImage() == null || slide.getImage().trim().isEmpty()) {
            slide.setImage("/img/territorio_suiza.jpg");
        }
        if (slide.getImageAlt() == null || slide.getImageAlt().trim().isEmpty()) {
            slide.setImageAlt(slide.getTitle());
        }
        return carouselSlideRepository.save(slide);
    }

    /** Actualiza los campos modificados de una diapositiva existente */
    public CarouselSlide actualizar(Long id, CarouselSlide nuevosDatos) {
        CarouselSlide existente = obtenerPorId(id);

        if (nuevosDatos.getTitle() != null && !nuevosDatos.getTitle().trim().isEmpty()) {
            existente.setTitle(nuevosDatos.getTitle().trim());
        }
        if (nuevosDatos.getDescription() != null && !nuevosDatos.getDescription().trim().isEmpty()) {
            existente.setDescription(nuevosDatos.getDescription().trim());
        }
        if (nuevosDatos.getButtonText() != null && !nuevosDatos.getButtonText().trim().isEmpty()) {
            existente.setButtonText(nuevosDatos.getButtonText().trim());
        }
        if (nuevosDatos.getImage() != null && !nuevosDatos.getImage().trim().isEmpty()) {
            existente.setImage(nuevosDatos.getImage().trim());
        }
        if (nuevosDatos.getImageAlt() != null && !nuevosDatos.getImageAlt().trim().isEmpty()) {
            existente.setImageAlt(nuevosDatos.getImageAlt().trim());
        }

        return carouselSlideRepository.save(existente);
    }

    /** Elimina una diapositiva por su ID */
    public void eliminar(Long id) {
        if (!carouselSlideRepository.existsById(id)) {
            throw new NoSuchElementException("Diapositiva no encontrada con id: " + id);
        }
        carouselSlideRepository.deleteById(id);
    }
}
