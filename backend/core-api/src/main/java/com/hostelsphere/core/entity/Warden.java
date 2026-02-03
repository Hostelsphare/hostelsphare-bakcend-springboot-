package com.hostelsphere.core.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "wardens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Warden {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hostel_id", nullable = false)
    private Hostel hostel;

    @Column(length = 100)
    private String designation;

    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
}
