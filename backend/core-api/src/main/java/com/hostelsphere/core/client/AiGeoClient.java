package com.hostelsphere.core.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * Client for the Python Geo service (geo-fence + fake GPS detection).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AiGeoClient {

    @Value("${ai.geo-service-url:http://localhost:8002}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Validate location against hostel geo-fence and run fake-GPS checks.
     */
    public Optional<GeoValidationResult> validate(
        BigDecimal centerLat, BigDecimal centerLng, int radiusMeters,
        BigDecimal userLat, BigDecimal userLng
    ) {
        String url = baseUrl + "/validate";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of(
            "center_lat", centerLat.doubleValue(),
            "center_lng", centerLng.doubleValue(),
            "radius_meters", radiusMeters,
            "user_lat", userLat.doubleValue(),
            "user_lng", userLng.doubleValue()
        );
        try {
            ResponseEntity<GeoValidationResult> resp = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                GeoValidationResult.class
            );
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return Optional.of(resp.getBody());
            }
        } catch (Exception e) {
            log.warn("Geo validation call failed: {}", e.getMessage());
        }
        return Optional.empty();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class GeoValidationResult {
        private boolean withinFence;
        private boolean suspectedFakeGps;
    }
}
