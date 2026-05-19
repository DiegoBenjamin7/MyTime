package com.mytime.app.repository;

import com.mytime.app.model.ProgressEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgressEntryRepository extends JpaRepository<ProgressEntry, Long> {
    List<ProgressEntry> findAllByOrderByRecordedAtDesc();
}
