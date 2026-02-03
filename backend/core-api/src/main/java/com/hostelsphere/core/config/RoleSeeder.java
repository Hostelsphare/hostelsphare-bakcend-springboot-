package com.hostelsphere.core.config;

import com.hostelsphere.core.entity.Role;
import com.hostelsphere.core.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Ensures default roles exist on application startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RoleSeeder {

    private final RoleRepository roleRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedRoles() {
        List<String> names = List.of("STUDENT", "WARDEN", "PARENT", "ADMIN");
        for (String name : names) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(Role.builder().name(name).build());
                log.info("Created role: {}", name);
            }
        }
    }
}
