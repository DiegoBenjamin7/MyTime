package com.mytime.app.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalTime;

@Entity
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private LocalTime wakeUpTime;
    private LocalTime sleepTime;
    private int dailyCalorieTarget;
    private int dailyProteinTarget;
    private int weeklyWorkoutGoal;
    private int weeklyStudyGoalHours;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalTime getWakeUpTime() {
        return wakeUpTime;
    }

    public void setWakeUpTime(LocalTime wakeUpTime) {
        this.wakeUpTime = wakeUpTime;
    }

    public LocalTime getSleepTime() {
        return sleepTime;
    }

    public void setSleepTime(LocalTime sleepTime) {
        this.sleepTime = sleepTime;
    }

    public int getDailyCalorieTarget() {
        return dailyCalorieTarget;
    }

    public void setDailyCalorieTarget(int dailyCalorieTarget) {
        this.dailyCalorieTarget = dailyCalorieTarget;
    }

    public int getDailyProteinTarget() {
        return dailyProteinTarget;
    }

    public void setDailyProteinTarget(int dailyProteinTarget) {
        this.dailyProteinTarget = dailyProteinTarget;
    }

    public int getWeeklyWorkoutGoal() {
        return weeklyWorkoutGoal;
    }

    public void setWeeklyWorkoutGoal(int weeklyWorkoutGoal) {
        this.weeklyWorkoutGoal = weeklyWorkoutGoal;
    }

    public int getWeeklyStudyGoalHours() {
        return weeklyStudyGoalHours;
    }

    public void setWeeklyStudyGoalHours(int weeklyStudyGoalHours) {
        this.weeklyStudyGoalHours = weeklyStudyGoalHours;
    }
}
