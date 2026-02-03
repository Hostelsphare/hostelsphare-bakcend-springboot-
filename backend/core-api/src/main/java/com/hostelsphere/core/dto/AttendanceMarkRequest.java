package com.hostelsphere.core.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class AttendanceMarkRequest {
    /** Base64-encoded face image (JPEG/PNG) */
    @NotNull
    private String faceImageBase64;

    @NotNull
    @DecimalMin("-90")
    @DecimalMax("90")
    private BigDecimal latitude;

    @NotNull
    @DecimalMin("-180")
    @DecimalMax("180")
    private BigDecimal longitude;

    /** Optional device info for audit */
    private Map<String, Object> deviceInfo;
}
