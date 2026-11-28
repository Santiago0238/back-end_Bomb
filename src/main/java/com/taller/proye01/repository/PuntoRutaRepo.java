package com.taller.proye01.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.taller.proye01.model.PuntoRuta;

@Repository
public interface PuntoRutaRepo extends JpaRepository<PuntoRuta, Integer> {

	List<PuntoRuta> findByRutaId(Integer rutaId);

	void deleteByRutaId(Integer rutaId);

	List<PuntoRuta> findByRutaIdOrderByOrdenAsc(Integer rutaId);

	/**
	 * Solo puntos de interés (waypoints con nombre). Excluye los vértices del
	 * recorrido que versiones anteriores guardaban uno por uno: sin nombre
	 * (seguimiento GPS / registro por coordenadas) o "Vértice GPS N" (KML).
	 * La forma del recorrido ya está completa en ruta.ruta_linea.
	 */
	@Query("""
			SELECT p FROM PuntoRuta p
			WHERE p.ruta.id = :rutaId
			  AND p.punto IS NOT NULL
			  AND p.nombre IS NOT NULL
			  AND TRIM(p.nombre) <> ''
			  AND p.nombre NOT LIKE 'Vértice GPS %'
			ORDER BY p.orden ASC
			""")
	List<PuntoRuta> findPuntosInteresByRutaId(@Param("rutaId") Integer rutaId);

}