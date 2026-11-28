package com.taller.proye01.servicioIMP;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.taller.proye01.DTO.WindResponseDTO;

class WindServiceTest {

    // Mismos valores que application.properties (sig.openmeteo.*, sig.viento.*, sig.zona-horaria)
    private static WindService crearServicio(RestTemplate restTemplate) {
        return new WindService(restTemplate, "https://api.open-meteo.com/v1/forecast",
                "America/La_Paz", 6, new double[] { -65.10, -21.85, -64.35, -21.20 });
    }

    @Test
    void requestsTarijaGridAndReturnsDocumentedWindMetadata() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        String response = IntStream.range(0, 36)
                .mapToObj(index -> """
                        {"latitude":-21.7,"longitude":-64.7,"current":{"wind_speed_10m":12.5,"wind_direction_10m":270,"time":"2026-11-10T12:00"}}
                        """.trim())
                .collect(java.util.stream.Collectors.joining(",", "[", "]"));

        server.expect(request -> {
                    URI uri = request.getURI();
                    assertEquals("api.open-meteo.com", uri.getHost());
                    assertEquals("/v1/forecast", uri.getPath());
                })
                .andExpect(method(HttpMethod.GET))
                .andExpect(queryParam("current", "wind_speed_10m,wind_direction_10m"))
                .andExpect(queryParam("wind_speed_unit", "kmh"))
                .andExpect(queryParam("timezone", "America/La_Paz"))
                .andRespond(withSuccess(response, MediaType.APPLICATION_JSON));

        WindResponseDTO result = crearServicio(restTemplate).getWind();

        assertEquals("Open-Meteo", result.provider());
        assertEquals("km/h", result.speedUnit());
        assertEquals("METEOROLOGICAL_FROM", result.directionConvention());
        assertEquals(36, result.points().size());
        assertEquals(12.5, result.points().get(0).windSpeed());
        assertEquals(270, result.points().get(0).windDirectionDegrees());
        assertEquals("2026-11-10T12:00", result.points().get(0).validTime());
        server.verify();
    }

    @Test
    void rejectsResponsesWithMissingWindPoints() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        server.expect(request -> { })
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertThrows(WindProviderException.class, () -> crearServicio(restTemplate).getWind());
        server.verify();
    }
}
