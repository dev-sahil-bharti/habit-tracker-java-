package com.example.habittracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
    uniqueConstraints = @UniqueConstraint(columnNames = { "habit_id", "logDate" })
)
public class HabitLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate logDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habit_id")
    private Habit habit;

    public HabitLog() {
    }

    public HabitLog(Habit habit, LocalDate logDate) {
        this.habit = habit;
        this.logDate = logDate;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public HabitLog setLogDate(LocalDate logDate) {
        this.logDate = logDate;
        return this;
    }

    public Habit getHabit() {
        return habit;
    }

    public HabitLog setHabit(Habit habit) {
        this.habit = habit;
        return this;
    }
}
