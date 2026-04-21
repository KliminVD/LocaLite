package com.localite.localite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExponentApplicationViewDto {

    private Long userEventId;          // id записи в user_event
    private Long userId;
    private String username;
    private String fullName;           // ФИО
    private String nickname;
    private String description;
    private String links;
    private boolean approved;
    private LocalDateTime appliedAt;   // joinedAt
}