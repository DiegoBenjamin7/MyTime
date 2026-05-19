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
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "http://localhost:5174"})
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
    @ResponseStatus(HttpStatus.CREATED)
    public TimeBlockResponse createTimeBlock(@Valid @RequestBody TimeBlockRequest request) {
        return service.createTimeBlock(request);
    }

    @PutMapping("/time-blocks/{id}")
    public TimeBlockResponse updateTimeBlock(@PathVariable Long id, @Valid @RequestBody TimeBlockRequest request) {
        return service.updateTimeBlock(id, request);
    }

    @DeleteMapping("/time-blocks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTimeBlock(@PathVariable Long id) {
        service.deleteTimeBlock(id);
    }

    @GetMapping("/meals")
    public List<MealEntryResponse> getMeals() {
        return service.getMeals();
    }

    @PostMapping("/meals")
    @ResponseStatus(HttpStatus.CREATED)
    public MealEntryResponse createMeal(@Valid @RequestBody MealEntryRequest request) {
        return service.createMeal(request);
    }

    @PutMapping("/meals/{id}")
    public MealEntryResponse updateMeal(@PathVariable Long id, @Valid @RequestBody MealEntryRequest request) {
        return service.updateMeal(id, request);
    }

    @DeleteMapping("/meals/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMeal(@PathVariable Long id) {
        service.deleteMeal(id);
    }

    @GetMapping("/progress")
    public List<ProgressEntryResponse> getProgressEntries() {
        return service.getProgressEntries();
    }

    @PostMapping("/progress")
    @ResponseStatus(HttpStatus.CREATED)
    public ProgressEntryResponse createProgressEntry(@Valid @RequestBody ProgressEntryRequest request) {
        return service.createProgressEntry(request);
    }

    @PutMapping("/progress/{id}")
    public ProgressEntryResponse updateProgressEntry(@PathVariable Long id, @Valid @RequestBody ProgressEntryRequest request) {
        return service.updateProgressEntry(id, request);
    }

    @DeleteMapping("/progress/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProgressEntry(@PathVariable Long id) {
        service.deleteProgressEntry(id);
    }
}
