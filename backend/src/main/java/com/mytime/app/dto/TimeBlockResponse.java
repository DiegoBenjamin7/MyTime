package com.mytime.app.dto;

import com.mytime.app.model.BlockCategory;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record TimeBlockResponse(
        Long id,
        String title,
        BlockCategory category,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        String location,
        String notes
) {
}
