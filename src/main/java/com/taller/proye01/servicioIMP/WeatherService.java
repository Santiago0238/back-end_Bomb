package com.taller.proye01.servicioIMP;

import org.springframework.beans.factory.annotation.Value;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherService {

    private final RestTemplate restTemplate;

    // URL de Open-Meteo: ver application.properties (sig.openmeteo.forecast-url)
    @Value("${sig.openmeteo.forecast-url}")
    private String openMeteoUrl;

    public WeatherService() {
        this.restTemplate = new RestTemplate();
    }

    public String getForecast(double latitude, double longitude) {
        // Usamos Locale.US para asegurar que los decimales usen punto (.) y no coma (,)
        String url = String.format(
            Locale.US, 
            "%s?latitude=%f&longitude=%f&hourly=temperature_2m",
            openMeteoUrl, latitude, longitude
        );
        
        return restTemplate.getForObject(url, String.class);
    }
}