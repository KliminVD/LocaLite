package com.localite.localite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventUpdateDto {

    private String title;
    private String description;
    private String category;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String location;
    private boolean isOnline;
    private Integer maxVisitors;
    private Integer maxExponents;
    private boolean allowsStandCustomization;
    private boolean isPaid;
    private BigDecimal ticketPrice;
    private int registrationDeadlineDays;
    private String organizerTelegramLink;
    private String eventTelegramLink;
    private String eventVkLink;
}