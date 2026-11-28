package com.taller.proye01.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;

class WebSecurityConfigCorsTest {

    @Test
    void allowsPublishedFrontendToCallMeteoredEndpoint() {
        String frontendOrigin = "https://pizza-frontend-git-main-santiago0238s-projects.vercel.app";
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/meteored/wind");
        CorsConfiguration cors = new WebSecurityConfig(java.util.List.of(frontendOrigin)).corsConfigurationSource()
                .getCorsConfiguration(request);

        assertNotNull(cors);
        assertEquals(frontendOrigin, cors.checkOrigin(frontendOrigin));
        assertTrue(cors.getAllowedMethods().contains("GET"));
        assertNull(cors.checkOrigin("https://untrusted.example"));
    }
}
