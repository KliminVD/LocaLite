package com.localite.localite.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 100)
    private String category;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @Column
    private LocalDateTime endDateTime;

    @Column(length = 500)
    private String location;

    @Column(nullable = false)
    private boolean isOnline = false;

    @Column(nullable = false)
    private Integer maxVisitors = 100;

    @Column(nullable = false)
    private Integer maxExponents = 30;

    @Column(nullable = false)
    private boolean allowsStandCustomization = false;

    @Column(nullable = false)
    private boolean isPaid = false;

    @Column(precision = 10, scale = 2)
    private BigDecimal ticketPrice = BigDecimal.ZERO;

    @Column(nullable = false)
    private int registrationDeadlineDays = 3;

    @Column(length = 500)
    private String organizerTelegramLink;

    @Column(length = 500)
    private String eventTelegramLink;

    @Column(length = 500)
    private String eventVkLink;

    @Column(nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}