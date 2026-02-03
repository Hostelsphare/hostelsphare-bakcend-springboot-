package com.hostelsphere.core.repository;

import com.hostelsphere.core.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByUserId(UUID userId);

    List<Student> findByHostelId(UUID hostelId);

    Optional<Student> findByRollNumber(String rollNumber);

    @Query("SELECT s FROM Student s JOIN FETCH s.user u JOIN FETCH u.roles WHERE s.user.id = :userId")
    Optional<Student> findByUserIdWithUserAndRoles(@Param("userId") UUID userId);
}
