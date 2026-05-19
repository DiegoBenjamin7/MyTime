package com.mytime.app.repository;

import com.mytime.app.model.MealEntry;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MealEntryRepository extends JpaRepository<MealEntry, Long> {
    List<MealEntry> findAllByOrderByEatenAtDesc();

    List<MealEntry> findByEatenAtBetweenOrderByEatenAtDesc(LocalDateTime start, LocalDateTime end);
}
