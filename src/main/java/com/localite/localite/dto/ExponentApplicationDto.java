package com.localite.localite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExponentApplicationDto {
    private String nickname;
    private String fullName;
    private String description;
    private String telegramLink;
    private String otherLinks;
}