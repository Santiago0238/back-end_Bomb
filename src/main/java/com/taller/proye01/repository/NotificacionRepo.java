package com.taller.proye01.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.taller.proye01.model.Notificacion;

@Repository
public interface NotificacionRepo
        extends JpaRepository<Notificacion, Integer> {

    List<Notificacion>
        findByUsuarioIdOrderByFechaCreacionDesc(Integer idUsuario);

    List<Notificacion>
        findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(
            Integer idUsuario
        );

    Long countByUsuarioIdAndLeidaFalse(Integer idUsuario);

    Optional<Notificacion> findByIdAndUsuarioId(
        Integer id,
        Integer idUsuario
    );
    
    @Modifying
    @Query("DELETE FROM Notificacion n WHERE n.alerta.id = :idAlerta")
    void deleteByAlertaId(@Param("idAlerta") Integer idAlerta);
    
}
