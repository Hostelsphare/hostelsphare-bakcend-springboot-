package com.hostelsphere.core.repository;

import com.hostelsphere.core.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BedRepository extends JpaRepository<Bed, UUID> {

    List<Bed> findByRoomIdOrderByBedNumber(UUID roomId);

    Optional<Bed> findByRoomIdAndBedNumber(UUID roomId, Integer bedNumber);
}
