package com.taller.proye01.DTO;

import java.time.Instant;
import java.util.List;

public record WindResponseDTO(
        String provider,
        String attribution,
        String attributionUrl,
        String licenseUrl,
        String speedUnit,
        String validTimeTimezone,
        String directionConvention,
        Instant retrievedAt,
        List<WindPointDTO> points) {
}
