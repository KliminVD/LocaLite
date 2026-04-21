package com.localite.localite.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_event",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "event_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_event_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_event_event"))
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_on_event", nullable = false)
    private RoleOnEvent roleOnEvent;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    @Column(name = "approved")
    private boolean approved = false;

    // Для посетителей
    @Column(name = "tickets_count")
    private Integer ticketsCount = 1;

    // Для экспонентов
    @Column(length = 2000)
    private String description;

    @Column(length = 1000)
    private String links;

    // Для экспонентов — кастомизация стенда
    @Column(length = 2000)
    private String standConfiguration;

    @Column(precision = 10, scale = 2)
    private BigDecimal standCost = BigDecimal.ZERO;

    @Column(length = 50)
    private String standNumber;

    @PrePersist
    protected void onCreate() {
        this.joinedAt = LocalDateTime.now();
    }
}