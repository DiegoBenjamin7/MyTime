package com.mytime.app.controller;

import com.mytime.app.dto.MealEntryRequest;
import com.mytime.app.dto.MealEntryResponse;
import com.mytime.app.dto.OverviewResponse;
import com.mytime.app.dto.ProfileRequest;
import com.mytime.app.dto.ProfileResponse;
import com.mytime.app.dto.ProgressEntryRequest;
import com.mytime.app.dto.ProgressEntryResponse;
import com.mytime.app.dto.TimeBlockRequest;
import com.mytime.app.dto.TimeBlockResponse;
import com.mytime.app.service.MyTimeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class MyTimeController {

    private final MyTimeService service;

    public MyTimeController(MyTimeService service) {
        this.service = service;
    }

    @GetMapping("/overview")
    public OverviewResponse getOverview() {
        return service.getOverview();
    }

    @GetMapping("/profile")
    public ProfileResponse getProfile() {
        return service.getProfile();
    }

    @PutMapping("/profile")
    public ProfileResponse updateProfile(@Valid @RequestBody ProfileRequest request) {
        return service.updateProfile(request);
    }

    @GetMapping("/time-blocks")
    public List<TimeBlockResponse> getTimeBlocks() {
        return service.getTimeBlocks();
    }

    @PostMapping("/time-blocks")
    public TimeBlockResponse createTimeBlock(@Valid @RequestBody TimeBlockRequest request) {
        return service.createTimeBlock(request);
    }

    @GetMapping("/meals")
    public List<MealEntryResponse> getMeals() {
        return service.getMeals();
    }

    @PostMapping("/meals")
    public MealEntryResponse createMeal(@Valid @RequestBody MealEntryRequest request) {
        return service.createMeal(request);
    }

    @GetMapping("/progress")
    public List<ProgressEntryResponse> getProgressEntries() {
        return service.getProgressEntries();
    }

    @PostMapping("/progress")
    public ProgressEntryResponse createProgressEntry(@Valid @RequestBody ProgressEntryRequest request) {
        return service.createProgressEntry(request);
    }
}
