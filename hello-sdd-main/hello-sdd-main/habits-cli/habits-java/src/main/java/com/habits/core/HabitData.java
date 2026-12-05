package com.habits.core;

import java.util.ArrayList;
import java.util.List;

public class HabitData {
    private int version = 1;
    private List<Habit> habits = new ArrayList<>();

    public HabitData() {}

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public List<Habit> getHabits() { return habits; }
    public void setHabits(List<Habit> habits) { this.habits = habits; }
}