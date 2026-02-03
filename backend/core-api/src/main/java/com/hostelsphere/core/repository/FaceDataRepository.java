package com.hostelsphere.core.repository;

import com.hostelsphere.core.entity.FaceData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FaceDataRepository extends JpaRepository<FaceData, UUID> {

    Optional<FaceData> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);
}
