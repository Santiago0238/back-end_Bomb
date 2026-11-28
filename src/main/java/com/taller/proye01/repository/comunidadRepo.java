package com.taller.proye01.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.taller.proye01.model.Comunidad;

public interface comunidadRepo extends JpaRepository<Comunidad, Integer> {

	 @Query("""
		        SELECT c
		        FROM Comunidad c
		        LEFT JOIN FETCH c.zonaRiesgo zr
		        WHERE LOWER(zr.nivelRiesgo) = LOWER(:nivelRiesgo)
		        ORDER BY c.id DESC
		    """)
		    List<Comunidad> filtrarPorNivelRiesgo(
		            @Param("nivelRiesgo") String nivelRiesgo
		    );
	 
	  @Query(
		        value = """
		            SELECT c.*
		            FROM comunidad c
		            WHERE c.ubicacion IS NOT NULL
		            ORDER BY ST_DistanceSphere(
		                c.ubicacion,
		                ST_SetSRID(
		                    ST_MakePoint(:longitud, :latitud),
		                    4326
		                )
		            )
		            LIMIT 1
		        """,
		        nativeQuery = true
		    )
		    List<Comunidad> buscarComunidadMasCercana(
		            @Param("latitud") Double latitud,
		            @Param("longitud") Double longitud
		    );

		    @Query(
		        value = """
		            SELECT ST_DistanceSphere(
		                c.ubicacion,
		                ST_SetSRID(
		                    ST_MakePoint(:longitud, :latitud),
		                    4326
		                )
		            )
		            FROM comunidad c
		            WHERE c.id = :idComunidad
		        """,
		        nativeQuery = true
		    )
		    Double calcularDistancia(
		            @Param("idComunidad") Integer idComunidad,
		            @Param("latitud") Double latitud,
		            @Param("longitud") Double longitud
		    );

		    List<Comunidad> findByNombreContainingIgnoreCase(String nombre);
}