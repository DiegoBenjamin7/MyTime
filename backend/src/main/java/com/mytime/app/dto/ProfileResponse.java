package com.mytime.app.dto;

import java.time.LocalTime;

public record ProfileResponse(
        Long id,
        String fullName,
        LocalTime wakeUpTime,
        LocalTime sleepTime,
        int dailyCalorieTarget,
        int dailyProteinTarget,
        int weeklyWorkoutGoal,
        int weeklyStudyGoalHours
) {
}
