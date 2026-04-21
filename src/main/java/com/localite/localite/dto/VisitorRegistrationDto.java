package com.localite.localite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitorRegistrationDto {
    private Integer ticketsCount = 1;   // по умолчанию 1 билет
}