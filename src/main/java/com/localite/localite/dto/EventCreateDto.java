package com.localite.localite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventCreateDto {

    private String title;
    private String description;
    private String category;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;               // null если не несколько дней
    private String location;
    private boolean isOnline = false;

    private Integer maxVisitors = 100;
    private Integer maxExponents = 30;

    private boolean allowsStandCustomization = false;
    private boolean isPaid = false;
    private BigDecimal ticketPrice = BigDecimal.ZERO;

    private int registrationDeadlineDays = 3;

    private String organizerTelegramLink;
    private String eventTelegramLink;
    private String eventVkLink;
}