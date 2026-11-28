package com.taller.proye01.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.taller.proye01.model.ZonaRiesgo;

@Repository
public interface ZonaDeRiesgoRepo
        extends JpaRepository<ZonaRiesgo, Integer> {

    // =========================================================
    // BUSCAR POR NIVEL
    // =========================================================

    List<ZonaRiesgo> findByNivelRiesgoIgnoreCase(
            String nivelRiesgo);

    // =========================================================
    // VERIFICAR NOMBRE
    // =========================================================

    boolean existsByNombreIgnoreCase(
            String nombre);

    // =========================================================
    // BUSCAR POR TEXTO
    // =========================================================

    @Query("""
        SELECT z
        FROM ZonaRiesgo z
        WHERE LOWER(z.nombre)
            LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(z.descripcion)
            LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(z.fuenteDatos)
            LIKE LOWER(CONCAT('%', :texto, '%'))
    """)
    List<ZonaRiesgo> buscarPorTexto(
            @Param("texto") String texto);

    // =========================================================
    // BUSCAR POR NOMBRE
    // =========================================================

    List<ZonaRiesgo> findByNombreContainingIgnoreCase(
            String nombre);

    // =========================================================
    // BUSCAR ZONAS DE RIESGO CERCANAS
    // =========================================================

    @Query(
        value = """
            SELECT z.*
            FROM zona_riesgo z
            WHERE z.poligono IS NOT NULL
            AND ST_DWithin(
                z.poligono::geography,
                ST_SetSRID(
                    ST_MakePoint(
                        :longitud,
                        :latitud
                    ),
                    4326
                )::geography,
                :distancia
            )
            ORDER BY ST_Distance(
                z.poligono::geography,
                ST_SetSRID(
                    ST_MakePoint(
                        :longitud,
                        :latitud
                    ),
                    4326
                )::geography
            )
        """,
        nativeQuery = true
    )
    List<ZonaRiesgo> buscarZonasCercanas(
            @Param("latitud") Double latitud,
            @Param("longitud") Double longitud,
            @Param("distancia") Double distancia
    );

    // =========================================================
    // CALCULAR DISTANCIA A UNA ZONA
    // =========================================================

    @Query(
        value = """
            SELECT ST_Distance(
                z.poligono::geography,
                ST_SetSRID(
                    ST_MakePoint(
                        :longitud,
                        :latitud
                    ),
                    4326
                )::geography
            )
            FROM zona_riesgo z
            WHERE z.id = :idZona
        """,
        nativeQuery = true
    )
    Double calcularDistanciaZona(
            @Param("idZona") Integer idZona,
            @Param("latitud") Double latitud,
            @Param("longitud") Double longitud
    );
}