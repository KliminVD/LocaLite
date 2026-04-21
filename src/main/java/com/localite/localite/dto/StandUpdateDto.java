package com.localite.localite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StandUpdateDto {

    private boolean hasLeftShelf;
    private boolean hasRightShelf;
    private boolean hasLeftPartition;
    private boolean hasRightPartition;

    private String friezeImageUrl;        // ссылка на загруженную картинку фриза

    private String additionalLinks;       // ссылки экспонента (можно обновлять)

    // totalCost будет рассчитываться на бэкенде
}