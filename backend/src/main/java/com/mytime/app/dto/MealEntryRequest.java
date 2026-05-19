package com.mytime.app.dto;

import com.mytime.app.model.MealType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record MealEntryRequest(
        @NotBlank String foodName,
        @NotNull MealType mealType,
        @Min(0) int calories,
        @Min(0) int proteinGrams,
        @Min(0) int carbsGrams,
        @Min(0) int fatGrams,
        @NotNull LocalDateTime eatenAt,
        String notes
) {
}
