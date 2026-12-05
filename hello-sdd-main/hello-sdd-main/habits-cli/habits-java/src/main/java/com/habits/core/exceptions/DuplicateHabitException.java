package com.habits.core.exceptions;

public class DuplicateHabitException extends HabitException {
    public DuplicateHabitException(String name) {
        super(name);
    }
}