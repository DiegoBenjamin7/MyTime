package com.mytime.app.dto;

import com.mytime.app.model.BlockCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record TimeBlockRequest(
        @NotBlank String title,
        @NotNull BlockCategory category,
        @NotNull DayOfWeek dayOfWeek,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        String location,
        String notes
) {
}
