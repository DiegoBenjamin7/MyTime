package com.mytime.app.dto;

import com.mytime.app.model.ProgressMetricType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProgressEntryRequest(
        @NotNull ProgressMetricType metricType,
        @NotNull BigDecimal value,
        @NotBlank String unit,
        @NotNull LocalDateTime recordedAt,
        String notes
) {
}
