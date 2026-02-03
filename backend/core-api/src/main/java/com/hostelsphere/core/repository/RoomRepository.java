package com.hostelsphere.core.repository;

import com.hostelsphere.core.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    List<Room> findByBlockIdOrderByRoomNumber(UUID blockId);
}
