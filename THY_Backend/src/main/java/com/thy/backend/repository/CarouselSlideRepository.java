package com.thy.backend.repository;

import com.thy.backend.model.CarouselSlide;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para consultar y gestionar las diapositivas del carrusel en PostgreSQL.
 */
@Repository
public interface CarouselSlideRepository extends JpaRepository<CarouselSlide, Long> {
}
