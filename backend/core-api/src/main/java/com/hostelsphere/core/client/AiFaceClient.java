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
import java.util.UUID;

/**
 * Client for the Python Face AI service (verify + anti-spoof).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AiFaceClient {

    @Value("${ai.face-service-url:http://localhost:8001}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Verify face image against stored embedding for the user.
     * @return verification result with confidence and anti-spoof passed flag
     */
    public Optional<FaceVerificationResult> verify(UUID userId, String faceImageBase64) {
        String url = baseUrl + "/verify";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of(
            "user_id", userId.toString(),
            "face_image_base64", faceImageBase64
        );
        try {
            ResponseEntity<FaceVerificationResult> resp = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                FaceVerificationResult.class
            );
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return Optional.of(resp.getBody());
            }
        } catch (Exception e) {
            log.warn("Face verification call failed: {}", e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Register face embedding for a user (called during onboarding).
     */
    public Optional<String> register(UUID userId, String faceImageBase64) {
        String url = baseUrl + "/register";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of(
            "user_id", userId.toString(),
            "face_image_base64", faceImageBase64
        );
        try {
            @SuppressWarnings("unchecked")
            ResponseEntity<Map> resp = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                Map.class
            );
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                Object ref = resp.getBody().get("embedding_ref");
                return Optional.ofNullable(ref != null ? ref.toString() : null);
            }
        } catch (Exception e) {
            log.warn("Face register call failed: {}", e.getMessage());
        }
        return Optional.empty();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class FaceVerificationResult {
        private boolean verified;
        private BigDecimal confidence;
        private boolean antiSpoofPassed;
    }
}
