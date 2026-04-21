package com.localite.localite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StandDto {

    private Long standId;
    private Long eventId;
    private Long userId;

    private boolean hasLeftShelf;
    private boolean hasRightShelf;
    private boolean hasLeftPartition;
    private boolean hasRightPartition;

    private String friezeImageUrl;
    private BigDecimal totalCost;
    private String additionalLinks;
}