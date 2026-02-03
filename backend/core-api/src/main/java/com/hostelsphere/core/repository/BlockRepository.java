package com.hostelsphere.core.repository;

import com.hostelsphere.core.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BlockRepository extends JpaRepository<Block, UUID> {

    List<Block> findByHostelIdOrderByName(UUID hostelId);
}
