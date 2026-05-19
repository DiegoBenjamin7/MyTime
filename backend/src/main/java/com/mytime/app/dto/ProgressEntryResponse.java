package com.mytime.app.dto;

import com.mytime.app.model.ProgressMetricType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProgressEntryResponse(
        Long id,
        ProgressMetricType metricType,
        BigDecimal value,
        String unit,
        LocalDateTime recordedAt,
        String notes
) {
}
