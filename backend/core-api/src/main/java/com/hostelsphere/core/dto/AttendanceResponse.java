package com.hostelsphere.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponse {
    private UUID id;
    private UUID studentId;
    private UUID hostelId;
    private Instant markedAt;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal confidenceScore;
    private Boolean antiSpoofPassed;
    private Boolean geoValid;
    private Map<String, Object> deviceInfo;
    private Instant createdAt;
}
