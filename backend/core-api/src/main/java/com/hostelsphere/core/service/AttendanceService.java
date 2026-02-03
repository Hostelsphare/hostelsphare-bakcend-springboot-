package com.hostelsphere.core.service;

import com.hostelsphere.core.client.AiFaceClient;
import com.hostelsphere.core.client.AiGeoClient;
import com.hostelsphere.core.dto.AttendanceMarkRequest;
import com.hostelsphere.core.dto.AttendanceResponse;
import com.hostelsphere.core.entity.Attendance;
import com.hostelsphere.core.entity.Hostel;
import com.hostelsphere.core.entity.Student;
import com.hostelsphere.core.repository.AttendanceRepository;
import com.hostelsphere.core.repository.StudentRepository;
import com.hostelsphere.core.repository.HostelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {

    private final StudentRepository studentRepository;
    private final HostelRepository hostelRepository;
    private final AttendanceRepository attendanceRepository;
    private final AiFaceClient aiFaceClient;
    private final AiGeoClient aiGeoClient;

    @Transactional
    public AttendanceResponse markAttendance(UUID userId, AttendanceMarkRequest request) {
        Student student = studentRepository.findByUserIdWithUserAndRoles(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Student profile not found"));
        Hostel hostel = student.getHostel();
        if (hostel.getGeoCenterLat() == null || hostel.getGeoCenterLng() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hostel geo-fence not configured");
        }
        int radius = hostel.getGeoRadiusMeters() != null ? hostel.getGeoRadiusMeters() : 200;

        // Already marked today?
        attendanceRepository.findTodayByStudentId(student.getId())
            .ifPresent(a -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Attendance already marked for today");
            });

        // Face verification (optional: if AI service unavailable, we can still allow with flag)
        AiFaceClient.FaceVerificationResult faceResult = aiFaceClient.verify(userId, request.getFaceImageBase64())
            .orElse(AiFaceClient.FaceVerificationResult.builder()
                .verified(false)
                .confidence(BigDecimal.ZERO)
                .antiSpoofPassed(false)
                .build());
        if (!faceResult.isVerified() || !faceResult.isAntiSpoofPassed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Face verification failed or anti-spoof check did not pass");
        }

        // Geo validation
        AiGeoClient.GeoValidationResult geoResult = aiGeoClient.validate(
            hostel.getGeoCenterLat(), hostel.getGeoCenterLng(), radius,
            request.getLatitude(), request.getLongitude()
        ).orElse(AiGeoClient.GeoValidationResult.builder()
            .withinFence(false)
            .suspectedFakeGps(true)
            .build());
        if (!geoResult.isWithinFence() || geoResult.isSuspectedFakeGps()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Location validation failed or fake GPS suspected");
        }

        Instant now = Instant.now();
        Attendance att = Attendance.builder()
            .student(student)
            .hostel(hostel)
            .markedAt(now)
            .latitude(request.getLatitude())
            .longitude(request.getLongitude())
            .confidenceScore(faceResult.getConfidence())
            .deviceInfo(request.getDeviceInfo())
            .antiSpoofPassed(faceResult.isAntiSpoofPassed())
            .geoValid(geoResult.isWithinFence() && !geoResult.isSuspectedFakeGps())
            .build();
        att = attendanceRepository.save(att);
        return toResponse(att);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMyAttendance(UUID userId, LocalDate from, LocalDate to, int limit) {
        Student student = studentRepository.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Student profile not found"));
        Instant fromInst = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInst = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        return attendanceRepository
            .findByStudentIdAndMarkedAtBetweenOrderByMarkedAtDesc(student.getId(), fromInst, toInst, PageRequest.of(0, limit))
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AttendanceResponse getToday(UUID userId) {
        Student student = studentRepository.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Student profile not found"));
        return attendanceRepository.findTodayByStudentId(student.getId())
            .map(this::toResponse)
            .orElse(null);
    }

    private AttendanceResponse toResponse(Attendance a) {
        return AttendanceResponse.builder()
            .id(a.getId())
            .studentId(a.getStudent().getId())
            .hostelId(a.getHostel().getId())
            .markedAt(a.getMarkedAt())
            .latitude(a.getLatitude())
            .longitude(a.getLongitude())
            .confidenceScore(a.getConfidenceScore())
            .antiSpoofPassed(a.getAntiSpoofPassed())
            .geoValid(a.getGeoValid())
            .deviceInfo(a.getDeviceInfo())
            .createdAt(a.getCreatedAt())
            .build();
    }
}
