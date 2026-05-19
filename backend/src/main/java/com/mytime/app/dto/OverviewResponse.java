package com.mytime.app.dto;

import java.util.List;

public record OverviewResponse(
        ProfileResponse profile,
        List<SummaryCard> cards,
        TodaySummary todaySummary,
        List<TimeBlockResponse> upcomingBlocks,
        List<MealEntryResponse> recentMeals,
        List<ProgressEntryResponse> recentProgress,
        List<String> suggestions
) {

    public record SummaryCard(String title, String value, String detail) {
    }

    public record TodaySummary(
            int consumedCalories,
            int calorieTarget,
            int consumedProtein,
            int proteinTarget,
            long studyMinutes,
            long workoutMinutes
    ) {
    }
}
