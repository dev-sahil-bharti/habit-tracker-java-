package com.example.habittracker.service;

import com.example.habittracker.model.Habit;
import com.example.habittracker.model.HabitLog;
import com.example.habittracker.repo.HabitLogRepository;
import com.example.habittracker.repo.HabitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class HabitService {

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;

    public HabitService(HabitRepository habitRepository, HabitLogRepository habitLogRepository) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
    }

    public List<Habit> getAllHabits() {
        return habitRepository.findAll();
    }

    public Habit createHabit(String name, String description) {
        Habit habit = new Habit(name, description);
        return habitRepository.save(habit);
    }

    public void deleteHabit(Long id) {
        habitRepository.deleteById(id);
    }

    public Optional<Habit> getHabit(Long id) {
        return habitRepository.findById(id);
    }

    @Transactional
    public boolean toggleHabitCompletion(Long habitId, LocalDate date) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        Optional<HabitLog> existing = habitLogRepository.findByHabitAndLogDate(habit, date);
        if (existing.isPresent()) {
            habitLogRepository.delete(existing.get());
            return false;
        } else {
            HabitLog log = new HabitLog(habit, date);
            habitLogRepository.save(log);
            return true;
        }
    }

    public List<LocalDate> getCompletedDates(Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        List<HabitLog> logs = habitLogRepository.findByHabit(habit);
        List<LocalDate> dates = new ArrayList<>();
        for (HabitLog log : logs) {
            dates.add(log.getLogDate());
        }
        return dates;
    }

    public int getCurrentStreak(Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        List<HabitLog> logs = habitLogRepository.findByHabit(habit);
        Set<LocalDate> dateSet = new HashSet<>();
        for (HabitLog log : logs) {
            dateSet.add(log.getLogDate());
        }

        int streak = 0;
        LocalDate today = LocalDate.now();
        LocalDate cursor = today;

        while (dateSet.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }

        return streak;
    }
}
