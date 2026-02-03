package com.hostelsphere.core.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LeaveRequest {
    @NotNull
    @FutureOrPresent
    private LocalDate fromDate;
    @NotNull
    private LocalDate toDate;
    private String reason;
}
