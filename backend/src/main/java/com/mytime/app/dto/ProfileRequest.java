package com.mytime.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record ProfileRequest(
        @NotBlank String fullName,
        @NotNull LocalTime wakeUpTime,
        @NotNull LocalTime sleepTime,
        @Min(1) int dailyCalorieTarget,
        @Min(1) int dailyProteinTarget,
        @Min(1) int weeklyWorkoutGoal,
        @Min(1) int weeklyStudyGoalHours
) {
}
