package com.hostelsphere.core.controller;

import com.hostelsphere.core.dto.AttendanceMarkRequest;
import com.hostelsphere.core.dto.AttendanceResponse;
import com.hostelsphere.core.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/mark")
    public ResponseEntity<AttendanceResponse> mark(
        Authentication auth,
        @Valid @RequestBody AttendanceMarkRequest request
    ) {
        UUID userId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(attendanceService.markAttendance(userId, request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<AttendanceResponse>> getMyAttendance(
        Authentication auth,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        @RequestParam(defaultValue = "30") int limit
    ) {
        UUID userId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(attendanceService.getMyAttendance(userId, from, to, limit));
    }

    @GetMapping("/me/today")
    public ResponseEntity<AttendanceResponse> getToday(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        AttendanceResponse today = attendanceService.getToday(userId);
        return today != null ? ResponseEntity.ok(today) : ResponseEntity.noContent().build();
    }
}
