package com.hostelsphere.core.service;

import com.hostelsphere.core.dto.LeaveRequest;
import com.hostelsphere.core.entity.Leave;
import com.hostelsphere.core.entity.Student;
import com.hostelsphere.core.entity.User;
import com.hostelsphere.core.repository.LeaveRepository;
import com.hostelsphere.core.repository.StudentRepository;
import com.hostelsphere.core.repository.WardenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final StudentRepository studentRepository;
    private final WardenRepository wardenRepository;

    @Transactional
    public Leave create(UUID userId, LeaveRequest request) {
        Student student = studentRepository.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Student profile not found"));
        if (request.getToDate().isBefore(request.getFromDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "to_date must be >= from_date");
        }
        Leave leave = Leave.builder()
            .student(student)
            .fromDate(request.getFromDate())
            .toDate(request.getToDate())
            .reason(request.getReason())
            .status("PENDING")
            .build();
        return leaveRepository.save(leave);
    }

    @Transactional(readOnly = true)
    public List<Leave> getMyLeaves(UUID userId, int limit) {
        Student student = studentRepository.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Student profile not found"));
        return leaveRepository.findByStudentIdOrderByCreatedAtDesc(student.getId(), PageRequest.of(0, limit));
    }

    @Transactional
    public Leave approve(UUID wardenUserId, UUID leaveId, boolean approve) {
        var warden = wardenRepository.findByUserId(wardenUserId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Warden profile not found"));
        Leave leave = leaveRepository.findById(leaveId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave not found"));
        if (!leave.getStudent().getHostel().getId().equals(warden.getHostel().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Leave belongs to another hostel");
        }
        if (!"PENDING".equals(leave.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Leave already processed");
        }
        leave.setStatus(approve ? "APPROVED" : "REJECTED");
        leave.setApprovedAt(Instant.now());
        leave.setApprovedBy(warden.getUser());
        return leaveRepository.save(leave);
    }
}
