package com.example.habittracker.controller;

import com.example.habittracker.model.Habit;
import com.example.habittracker.service.HabitService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/habits")
@CrossOrigin(origins = "*")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @GetMapping
    public List<Habit> getHabits() {
        return habitService.getAllHabits();
    }

    @PostMapping
    public Habit createHabit(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String description = body.getOrDefault("description", "");
        return habitService.createHabit(name, description);
    }

    @DeleteMapping("/{id}")
    public void deleteHabit(@PathVariable Long id) {
        habitService.deleteHabit(id);
    }

    @PostMapping("/{id}/toggle")
    public Map<String, Object> toggleCompletion(
            @PathVariable Long id,
            @RequestParam String date
    ) {
        LocalDate d = LocalDate.parse(date);
        boolean completed = habitService.toggleHabitCompletion(id, d);
        int currentStreak = habitService.getCurrentStreak(id);

        return Map.of(
                "completed", completed,
                "currentStreak", currentStreak
        );
    }

    @GetMapping("/{id}/dates")
    public List<String> getCompletedDates(@PathVariable Long id) {
        return habitService.getCompletedDates(id)
                .stream()
                .map(LocalDate::toString)
                .toList();
    }

    @GetMapping("/{id}/streak")
    public Map<String, Integer> getCurrentStreak(@PathVariable Long id) {
        int streak = habitService.getCurrentStreak(id);
        return Map.of("streak", streak);
    }
}
