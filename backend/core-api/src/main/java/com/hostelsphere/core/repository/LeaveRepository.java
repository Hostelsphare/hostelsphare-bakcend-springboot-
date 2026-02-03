package com.hostelsphere.core.repository;

import com.hostelsphere.core.entity.Leave;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LeaveRepository extends JpaRepository<Leave, UUID> {

    List<Leave> findByStudentIdOrderByCreatedAtDesc(UUID studentId, Pageable pageable);

    Page<Leave> findByStudentHostelIdAndStatus(UUID hostelId, String status, Pageable pageable);
}
