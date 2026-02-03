package com.hostelsphere.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ComplaintRequest {
    @NotBlank
    @Size(max = 255)
    private String subject;
    @NotBlank
    private String description;
    @Size(max = 50)
    private String category;
    private String priority; // LOW, MEDIUM, HIGH
}
