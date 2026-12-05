package com.habits.core;

import com.habits.core.exceptions.*;
import java.time.LocalDate;

import java.util.*;
import java.util.stream.Collectors;

public class HabitCore {

    public static String normalize(String name) {
        return name.trim().toLowerCase();
    }

    private static Habit find(HabitData data, String name) {
        String key = normalize(name);
        for (Habit h : data.getHabits()) {
            if (normalize(h.getName()).equals(key)) {
                return h;
            }
        }
        return null;
    }

    public static HabitData addHabit(HabitData data, String name, LocalDate today) throws HabitException {
        String displayName = name.trim();
        if (displayName.isEmpty()) {
            throw new EmptyNameException(name);
        }

        Habit existing = find(data, displayName);
        if (existing != null) {
            throw new DuplicateHabitException(existing.getName());
        }

        Habit newHabit = new Habit(displayName, today.toString(), new ArrayList<>());
        data.getHabits().add(newHabit);
        return data;
    }

    public static class MarkDoneResult {
        public final HabitData data;
        public final boolean alreadyDone;

        public MarkDoneResult(HabitData data, boolean alreadyDone) {
            this.data = data;
            this.alreadyDone = alreadyDone;
        }
    }

    public static MarkDoneResult markDone(HabitData data, String name, LocalDate today) throws HabitException {
        Habit habit = find(data, name);
        if (habit == null) {
            throw new HabitNotFoundException(name.trim());
        }

        String stamp = today.toString();
        boolean alreadyDone = habit.getCompletions().contains(stamp);

        if (!alreadyDone) {
            Set<String> set = new HashSet<>(habit.getCompletions());
            set.add(stamp);
            List<String> sorted = new ArrayList<>(set);
            Collections.sort(sorted);
            habit.setCompletions(sorted);
        }

        return new MarkDoneResult(data, alreadyDone);
    }

    public static int streak(List<String> completions, LocalDate today) {
        if (completions == null || completions.isEmpty()) {
            return 0;
        }

        List<LocalDate> days = completions.stream()
                .map(LocalDate::parse)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        if (days.isEmpty()) {
            return 0;
        }

        LocalDate last = days.get(days.size() - 1);
        if (last.isBefore(today.minusDays(1))) {
            return 0;
        }

        int count = 1;
        LocalDate expected = last.minusDays(1);

        for (int i = days.size() - 2; i >= 0; i--) {
            LocalDate day = days.get(i);
            if (!day.equals(expected)) {
                break;
            }
            count++;
            expected = expected.minusDays(1);
        }

        return count;
    }

    public static class HabitRow {
        public final String name;
        public final int streak;

        public HabitRow(String name, int streak) {
            this.name = name;
            this.streak = streak;
        }
    }

    public static List<HabitRow> listHabits(HabitData data, LocalDate today) {
        List<HabitRow> rows = new ArrayList<>();
        for (Habit h : data.getHabits()) {
            rows.add(new HabitRow(h.getName(), streak(h.getCompletions(), today)));
        }

        rows.sort((a, b) -> {
            int cmpStreak = Integer.compare(b.streak, a.streak);
            if (cmpStreak != 0) return cmpStreak;
            return a.name.toLowerCase().compareTo(b.name.toLowerCase());
        });

        return rows;
    }
}