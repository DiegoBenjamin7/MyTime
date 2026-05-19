package com.mytime.app.repository;

import com.mytime.app.model.TimeBlock;
import java.time.DayOfWeek;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimeBlockRepository extends JpaRepository<TimeBlock, Long> {
    List<TimeBlock> findAllByOrderByDayOfWeekAscStartTimeAsc();

    List<TimeBlock> findByDayOfWeekOrderByStartTimeAsc(DayOfWeek dayOfWeek);
}
