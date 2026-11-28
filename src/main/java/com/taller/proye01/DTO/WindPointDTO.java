package com.taller.proye01.DTO;

public record WindPointDTO(
        double latitude,
        double longitude,
        double windSpeed,
        double windDirectionDegrees,
        String directionConvention,
        String validTime) {
}
