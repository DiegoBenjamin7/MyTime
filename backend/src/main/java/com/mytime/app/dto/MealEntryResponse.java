package com.mytime.app.dto;

import com.mytime.app.model.MealType;
import java.time.LocalDateTime;

public record MealEntryResponse(
        Long id,
        String foodName,
        MealType mealType,
        int calories,
        int proteinGrams,
        int carbsGrams,
        int fatGrams,
        LocalDateTime eatenAt,
        String notes
) {
}
