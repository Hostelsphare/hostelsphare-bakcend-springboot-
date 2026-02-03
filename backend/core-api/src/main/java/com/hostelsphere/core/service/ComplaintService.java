package com.hostelsphere.core.service;

import com.hostelsphere.core.dto.ComplaintRequest;
import com.hostelsphere.core.entity.Complaint;
import com.hostelsphere.core.entity.Student;
import com.hostelsphere.core.entity.User;
import com.hostelsphere.core.repository.ComplaintRepository;
import com.hostelsphere.core.repository.StudentRepository;
import com.hostelsphere.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Transactional
    public Complaint create(UUID userId, ComplaintRequest request) {
        Student student = studentRepository.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Student profile not found"));
        Complaint c = Complaint.builder()
            .student(student)
            .subject(request.getSubject())
            .description(request.getDescription())
            .category(request.getCategory())
            .priority(request.getPriority() != null ? request.getPriority() : "MEDIUM")
            .status("OPEN")
            .build();
        return complaintRepository.save(c);
    }

    @Transactional(readOnly = true)
    public List<Complaint> getMyComplaints(UUID userId, int limit) {
        Student student = studentRepository.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Student profile not found"));
        return complaintRepository.findByStudentIdOrderByCreatedAtDesc(student.getId(), PageRequest.of(0, limit));
    }

    @Transactional
    public Complaint updateStatus(UUID complaintId, String status, UUID assignedToUserId) {
        Complaint c = complaintRepository.findById(complaintId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Complaint not found"));
        c.setStatus(status);
        if (assignedToUserId != null) {
            User assignee = userRepository.findById(assignedToUserId).orElse(null);
            c.setAssignedTo(assignee);
        }
        if ("RESOLVED".equals(status) || "CLOSED".equals(status)) {
            c.setResolvedAt(java.time.Instant.now());
        }
        return complaintRepository.save(c);
    }
}
