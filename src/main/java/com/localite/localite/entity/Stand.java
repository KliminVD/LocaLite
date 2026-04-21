package com.localite.localite.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stands")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Внешний ключ на user_event (только для экспонентов)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_event_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_stand_user_event"))
    private UserEvent userEvent;

    // Параметры кастомизации стенда
    @Column(name = "has_left_shelf")
    private boolean hasLeftShelf = false;

    @Column(name = "has_right_shelf")
    private boolean hasRightShelf = false;

    @Column(name = "has_left_partition")
    private boolean hasLeftPartition = false;

    @Column(name = "has_right_partition")
    private boolean hasRightPartition = false;

    @Column(name = "frieze_image_url", length = 500)
    private String friezeImageUrl;           // картинка для верхней панели (фриз)

    @Column(name = "total_cost", precision = 10, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "additional_links", length = 1000)
    private String additionalLinks;          // ссылки экспонента

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}