package com.taller.proye01.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.taller.proye01.model.Aviso;

@Repository
public interface AvisoRepo extends JpaRepository<Aviso, Integer> {

    List<Aviso> findAllByOrderByFechaRegistroDesc();

    List<Aviso> findByEstadoIgnoreCaseOrderByFechaRegistroDesc(
            String estado
    );

    List<Aviso> findByNivelConfianzaIgnoreCaseOrderByFechaRegistroDesc(
            String nivelConfianza
    );
}