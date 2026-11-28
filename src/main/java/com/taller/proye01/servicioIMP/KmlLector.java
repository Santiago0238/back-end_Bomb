package com.taller.proye01.servicioIMP;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LinearRing;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Lee un KML por Placemark: conserva el nombre, la descripción y la fecha
 * (TimeStamp/when) de cada elemento y respeta su tipo de geometría
 * (Point, LineString, Polygon, MultiGeometry y gx:Track).
 */
final class KmlLector {

	/** Geometría de un Placemark con sus datos descriptivos. */
	record ElementoKml(Geometry geometria, String nombre, String descripcion, String fecha) {
	}

	private final GeometryFactory geometryFactory;

	KmlLector(GeometryFactory geometryFactory) {
		this.geometryFactory = geometryFactory;
	}

	List<ElementoKml> leer(InputStream entrada) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		// Seguridad XML: prevenir XXE
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
		factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
		factory.setXIncludeAware(false);
		factory.setExpandEntityReferences(false);

		Document doc = factory.newDocumentBuilder().parse(entrada);
		List<ElementoKml> elementos = new ArrayList<>();

		NodeList placemarks = doc.getElementsByTagNameNS("*", "Placemark");
		for (int i = 0; i < placemarks.getLength(); i++) {
			Element placemark = (Element) placemarks.item(i);
			String nombre = texto(hijoDirecto(placemark, "name"));
			String descripcion = texto(hijoDirecto(placemark, "description"));
			String fecha = texto(primerDescendiente(placemark, "when"));

			List<Geometry> geometrias = new ArrayList<>();
			agregarGeometrias(placemark, geometrias);
			for (Geometry geometria : geometrias) {
				geometria.setSRID(4326);
				elementos.add(new ElementoKml(geometria, nombre, descripcion, fecha));
			}
		}

		// KML sin Placemark (poco común): se usa cada <coordinates> suelto.
		if (elementos.isEmpty()) {
			NodeList coordenadas = doc.getElementsByTagNameNS("*", "coordinates");
			for (int i = 0; i < coordenadas.getLength(); i++) {
				Geometry geometria = geometriaDesdeCoordenadas(leerCoordenadas(coordenadas.item(i).getTextContent()));
				if (geometria != null) {
					geometria.setSRID(4326);
					elementos.add(new ElementoKml(geometria, null, null, null));
				}
			}
		}

		return elementos;
	}

	private void agregarGeometrias(Element padre, List<Geometry> salida) {
		NodeList hijos = padre.getChildNodes();
		for (int i = 0; i < hijos.getLength(); i++) {
			if (!(hijos.item(i) instanceof Element hijo)) continue;

			switch (nombreLocal(hijo)) {
			case "Point" -> {
				List<Coordinate> c = leerCoordenadas(texto(hijoDirecto(hijo, "coordinates")));
				if (!c.isEmpty()) salida.add(geometryFactory.createPoint(c.get(0)));
			}
			case "LineString" -> {
				List<Coordinate> c = leerCoordenadas(texto(hijoDirecto(hijo, "coordinates")));
				if (c.size() >= 2) salida.add(geometryFactory.createLineString(c.toArray(new Coordinate[0])));
			}
			case "Polygon" -> {
				Element exterior = primerDescendiente(hijo, "outerBoundaryIs");
				Element anillo = exterior != null ? primerDescendiente(exterior, "coordinates") : null;
				Geometry poligono = crearPoligono(leerCoordenadas(texto(anillo)));
				if (poligono != null) salida.add(poligono);
			}
			case "Track" -> { // gx:Track (Google Earth): <gx:coord>lon lat alt</gx:coord>
				List<Coordinate> c = new ArrayList<>();
				NodeList puntos = hijo.getElementsByTagNameNS("*", "coord");
				for (int j = 0; j < puntos.getLength(); j++) {
					String[] p = puntos.item(j).getTextContent().trim().split("\\s+");
					Coordinate coordenada = crearCoordenada(p);
					if (coordenada != null) c.add(coordenada);
				}
				if (c.size() >= 2) salida.add(geometryFactory.createLineString(c.toArray(new Coordinate[0])));
			}
			case "MultiGeometry", "MultiTrack" -> agregarGeometrias(hijo, salida);
			default -> {
			}
			}
		}
	}

	private Geometry geometriaDesdeCoordenadas(List<Coordinate> c) {
		if (c.isEmpty()) return null;
		if (c.size() == 1) return geometryFactory.createPoint(c.get(0));
		boolean cerrada = c.size() >= 4 && c.get(0).equals2D(c.get(c.size() - 1));
		return cerrada ? crearPoligono(c) : geometryFactory.createLineString(c.toArray(new Coordinate[0]));
	}

	private Geometry crearPoligono(List<Coordinate> c) {
		if (c.size() < 3) return null;
		List<Coordinate> anillo = new ArrayList<>(c);
		if (!anillo.get(0).equals2D(anillo.get(anillo.size() - 1))) {
			anillo.add(new Coordinate(anillo.get(0)));
		}
		if (anillo.size() < 4) return null;
		LinearRing ring = geometryFactory.createLinearRing(anillo.toArray(new Coordinate[0]));
		return geometryFactory.createPolygon(ring, null);
	}

	// Tuplas "lon,lat[,alt]" separadas por espacios o saltos de línea. Se guarda
	// en 2D, como el resto de las capas.
	private List<Coordinate> leerCoordenadas(String texto) {
		List<Coordinate> coordenadas = new ArrayList<>();
		if (texto == null || texto.isBlank()) return coordenadas;
		for (String tupla : texto.trim().split("\\s+")) {
			Coordinate c = crearCoordenada(tupla.split(","));
			if (c != null) coordenadas.add(c);
		}
		return coordenadas;
	}

	private Coordinate crearCoordenada(String[] partes) {
		if (partes.length < 2) return null;
		try {
			double lon = Double.parseDouble(partes[0].trim());
			double lat = Double.parseDouble(partes[1].trim());
			if (!Double.isFinite(lon) || !Double.isFinite(lat)) return null;
			return new Coordinate(lon, lat);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static String nombreLocal(Node nodo) {
		String local = nodo.getLocalName();
		return local != null ? local : nodo.getNodeName().replaceFirst("^.*:", "");
	}

	private static Element hijoDirecto(Element padre, String nombre) {
		NodeList hijos = padre.getChildNodes();
		for (int i = 0; i < hijos.getLength(); i++) {
			if (hijos.item(i) instanceof Element e && nombre.equals(nombreLocal(e))) return e;
		}
		return null;
	}

	private static Element primerDescendiente(Element padre, String nombre) {
		NodeList lista = padre.getElementsByTagNameNS("*", nombre);
		return lista.getLength() > 0 ? (Element) lista.item(0) : null;
	}

	private static String texto(Element elemento) {
		if (elemento == null) return null;
		String t = elemento.getTextContent();
		return t == null || t.isBlank() ? null : t.trim();
	}
}
