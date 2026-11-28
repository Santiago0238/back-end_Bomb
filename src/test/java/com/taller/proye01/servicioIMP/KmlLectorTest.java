package com.taller.proye01.servicioIMP;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;

class KmlLectorTest {

	private static final String KML = """
			<?xml version="1.0" encoding="UTF-8"?>
			<kml xmlns="http://www.opengis.net/kml/2.2">
			  <Document>
			    <Placemark>
			      <name>Recorrido</name>
			      <LineString><coordinates>
			        -64.82,-21.58,2100 -64.819,-21.577,2140 -64.818,-21.575,2150
			      </coordinates></LineString>
			    </Placemark>
			    <Placemark>
			      <name>Claro de rocas </name>
			      <TimeStamp>
			        <when>2026-06-20T16:42:36-04:00</when>
			      </TimeStamp>
			      <styleUrl>#style1</styleUrl>
			      <Point>
			        <coordinates>
			          -64.8190867668945,-21.5770194207447,2145.76977539062
			        </coordinates>
			      </Point>
			    </Placemark>
			  </Document>
			</kml>
			""";

	@Test
	void conservaPuntosConNombreYFechaYLasLineasNoSeCierranComoPoligono() throws Exception {
		KmlLector lector = new KmlLector(new GeometryFactory(new PrecisionModel(), 4326));

		List<KmlLector.ElementoKml> elementos = lector
				.leer(new ByteArrayInputStream(KML.strip().getBytes(StandardCharsets.UTF_8)));

		assertEquals(2, elementos.size());

		KmlLector.ElementoKml linea = elementos.get(0);
		assertEquals("LineString", linea.geometria().getGeometryType());
		assertEquals(3, linea.geometria().getNumPoints());

		KmlLector.ElementoKml punto = elementos.get(1);
		assertEquals("Point", punto.geometria().getGeometryType());
		assertEquals("Claro de rocas", punto.nombre());
		assertEquals("2026-06-20T16:42:36-04:00", punto.fecha());
		assertEquals(-64.8190867668945, punto.geometria().getCoordinate().x, 1e-12);
		assertEquals(-21.5770194207447, punto.geometria().getCoordinate().y, 1e-12);
		assertEquals(4326, punto.geometria().getSRID());
	}
}
