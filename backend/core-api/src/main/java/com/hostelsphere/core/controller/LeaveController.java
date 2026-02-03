package com.hostelsphere.core.controller;

import com.hostelsphere.core.dto.LeaveRequest;
import com.hostelsphere.core.entity.Leave;
import com.hostelsphere.core.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    public ResponseEntity<Leave> create(Authentication auth, @Valid @RequestBody LeaveRequest request) {
        UUID userId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(leaveService.create(userId, request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<Leave>> getMyLeaves(
        Authentication auth,
        @RequestParam(defaultValue = "20") int limit
    ) {
        UUID userId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(leaveService.getMyLeaves(userId, limit));
    }

    @PostMapping("/{leaveId}/approve")
    public ResponseEntity<Leave> approve(
        Authentication auth,
        @PathVariable UUID leaveId,
        @RequestBody Map<String, Boolean> body
    ) {
        UUID wardenUserId = UUID.fromString(auth.getName());
        boolean approved = body.getOrDefault("approved", true);
        return ResponseEntity.ok(leaveService.approve(wardenUserId, leaveId, approved));
    }
}
