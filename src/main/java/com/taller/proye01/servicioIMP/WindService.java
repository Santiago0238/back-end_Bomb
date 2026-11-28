package com.taller.proye01.servicioIMP;


import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.taller.proye01.DTO.WindPointDTO;
import com.taller.proye01.DTO.WindResponseDTO;

@Service
public class WindService {

    private static final String DIRECTION_CONVENTION = "METEOROLOGICAL_FROM";

    private final RestTemplate restTemplate;
    private final String apiUrl;
    private final String timezone;
    private final int gridSize;
    private final double west;
    private final double south;
    private final double east;
    private final double north;

    // Configuración: ver application.properties (sig.openmeteo.*, sig.viento.*, sig.zona-horaria)
    public WindService(RestTemplate restTemplate,
            @Value("${sig.openmeteo.forecast-url}") String apiUrl,
            @Value("${sig.zona-horaria}") String timezone,
            @Value("${sig.viento.grid-size}") int gridSize,
            @Value("${sig.viento.area}") double[] area) {
        if (area == null || area.length != 4) {
            throw new IllegalArgumentException("sig.viento.area debe tener 4 valores: oeste,sur,este,norte");
        }
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
        this.timezone = timezone;
        this.gridSize = gridSize;
        this.west = area[0];
        this.south = area[1];
        this.east = area[2];
        this.north = area[3];
    }

    public WindResponseDTO getWind() {
        List<GridPoint> grid = makeGrid();
        String latitudes = grid.stream()
                .map(point -> String.format(Locale.US, "%.4f", point.latitude()))
                .collect(Collectors.joining(","));
        String longitudes = grid.stream()
                .map(point -> String.format(Locale.US, "%.4f", point.longitude()))
                .collect(Collectors.joining(","));

        var uri = UriComponentsBuilder.fromUriString(apiUrl)
                .queryParam("latitude", latitudes)
                .queryParam("longitude", longitudes)
                .queryParam("current", "wind_speed_10m,wind_direction_10m")
                .queryParam("wind_speed_unit", "kmh")
                .queryParam("timezone", timezone)
                .queryParam("forecast_days", 1)
                .build()
                .encode()
                .toUri();

        final JsonNode response;
        try {
            response = restTemplate.getForObject(uri, JsonNode.class);
        } catch (RestClientException ex) {
            throw new WindProviderException("No se pudo consultar Open-Meteo.", ex);
        }

        List<JsonNode> rows = new ArrayList<>();
        if (response != null && response.isArray()) {
            response.forEach(rows::add);
        } else if (response != null && response.isObject()) {
            rows.add(response);
        }

        if (rows.size() != grid.size()) {
            throw new WindProviderException("Open-Meteo no devolvió los 36 puntos de viento esperados.");
        }

        List<WindPointDTO> points = new ArrayList<>(rows.size());
        for (JsonNode row : rows) {
            points.add(parsePoint(row));
        }

        return new WindResponseDTO(
                "Open-Meteo",
                "Weather data by Open-Meteo.com",
                "https://open-meteo.com/",
                "https://creativecommons.org/licenses/by/4.0/",
                "km/h",
                timezone,
                DIRECTION_CONVENTION,
                Instant.now(),
                List.copyOf(points));
    }

    private List<GridPoint> makeGrid() {
        List<GridPoint> points = new ArrayList<>(gridSize * gridSize);
        for (int y = 0; y < gridSize; y++) {
            for (int x = 0; x < gridSize; x++) {
                double latitude = south + (y + 0.5) * (north - south) / gridSize;
                double longitude = west + (x + 0.5) * (east - west) / gridSize;
                points.add(new GridPoint(latitude, longitude));
            }
        }
        return points;
    }

    private static WindPointDTO parsePoint(JsonNode row) {
        JsonNode current = row.path("current");
        double latitude = finiteNumber(row, "latitude");
        double longitude = finiteNumber(row, "longitude");
        double speed = finiteNumber(current, "wind_speed_10m");
        double direction = finiteNumber(current, "wind_direction_10m");
        String validTime = current.path("time").asText(null);

        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180
                || speed < 0 || direction < 0 || direction > 360
                || validTime == null || validTime.isBlank()) {
            throw new WindProviderException("Open-Meteo devolvió un punto de viento inválido.");
        }
        try {
            LocalDateTime.parse(validTime);
        } catch (RuntimeException ex) {
            throw new WindProviderException("Open-Meteo devolvió una hora de observación inválida.", ex);
        }

        return new WindPointDTO(latitude, longitude, speed, direction, DIRECTION_CONVENTION, validTime);
    }

    private static double finiteNumber(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isNumber() || !Double.isFinite(value.doubleValue())) {
            throw new WindProviderException("Open-Meteo no devolvió un valor numérico válido para " + field + ".");
        }
        return value.doubleValue();
    }

    private record GridPoint(double latitude, double longitude) {
    }
}
