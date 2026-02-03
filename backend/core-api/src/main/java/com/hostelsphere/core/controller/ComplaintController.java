package com.hostelsphere.core.controller;

import com.hostelsphere.core.dto.ComplaintRequest;
import com.hostelsphere.core.entity.Complaint;
import com.hostelsphere.core.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    public ResponseEntity<Complaint> create(Authentication auth, @Valid @RequestBody ComplaintRequest request) {
        UUID userId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(complaintService.create(userId, request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<Complaint>> getMyComplaints(
        Authentication auth,
        @RequestParam(defaultValue = "20") int limit
    ) {
        UUID userId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(complaintService.getMyComplaints(userId, limit));
    }

    @PatchMapping("/{complaintId}")
    public ResponseEntity<Complaint> updateStatus(
        Authentication auth,
        @PathVariable UUID complaintId,
        @RequestBody Map<String, Object> body
    ) {
        String status = (String) body.get("status");
        UUID assignedTo = body.get("assignedTo") != null ? UUID.fromString(body.get("assignedTo").toString()) : null;
        return ResponseEntity.ok(complaintService.updateStatus(complaintId, status, assignedTo));
    }
}
