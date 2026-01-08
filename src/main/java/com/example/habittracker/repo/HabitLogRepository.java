package com.example.habittracker.repo;

import com.example.habittracker.model.HabitLog;
import com.example.habittracker.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HabitLogRepository extends JpaRepository<HabitLog, Long> {

    List<HabitLog> findByHabit(Habit habit);

    Optional<HabitLog> findByHabitAndLogDate(Habit habit, LocalDate date);

    List<HabitLog> findByHabitAndLogDateBetween(Habit habit, LocalDate start, LocalDate end);
}
