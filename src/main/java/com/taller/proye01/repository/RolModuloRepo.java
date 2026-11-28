package com.taller.proye01.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.taller.proye01.model.RolModulo;
import com.taller.proye01.model.RolModuloPK;

@Repository
public interface RolModuloRepo
        extends JpaRepository<RolModulo, RolModuloPK> {

    @Query("""
        SELECT rm
        FROM RolModulo rm
        JOIN FETCH rm.modulo
        WHERE rm.rol.id = :idRol
        ORDER BY rm.modulo.nombre
        """)
    List<RolModulo> listarPorRol(@Param("idRol") Integer idRol);

    boolean existsById_IdRolAndId_IdModulo(
        Integer idRol,
        Integer idModulo
    );
}