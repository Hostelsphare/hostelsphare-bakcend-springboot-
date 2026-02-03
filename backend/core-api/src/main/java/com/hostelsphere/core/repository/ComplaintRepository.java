package com.hostelsphere.core.repository;

import com.hostelsphere.core.entity.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ComplaintRepository extends JpaRepository<Complaint, UUID> {

    List<Complaint> findByStudentIdOrderByCreatedAtDesc(UUID studentId, Pageable pageable);

    Page<Complaint> findByStudentHostelIdAndStatus(UUID hostelId, String status, Pageable pageable);

    Page<Complaint> findByAssignedToId(UUID wardenUserId, Pageable pageable);
}
