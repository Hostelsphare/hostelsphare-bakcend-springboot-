package com.hostelsphere.core.repository;

import com.hostelsphere.core.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    List<Attendance> findByStudentIdAndMarkedAtBetweenOrderByMarkedAtDesc(
        UUID studentId, Instant from, Instant to, Pageable pageable);

    Page<Attendance> findByHostelIdAndMarkedAtBetweenOrderByMarkedAtDesc(
        UUID hostelId, Instant from, Instant to, Pageable pageable);

    @Query("SELECT a FROM Attendance a WHERE a.student.id = :studentId AND DATE(a.markedAt) = CURRENT_DATE")
    Optional<Attendance> findTodayByStudentId(@Param("studentId") UUID studentId);

    long countByStudentIdAndMarkedAtBetween(UUID studentId, Instant from, Instant to);
}
