package com.thy.backend.repository;

import com.thy.backend.model.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    @Query("SELECT t FROM Transaccion t WHERE t.id = :codigo")
    Optional<Transaccion> buscarPorCodigo(@Param("codigo") String codigo);

    List<Transaccion> findAllByOrderByDbIdDesc();
}
