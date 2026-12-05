package com.habits.core.exceptions;

public class HabitNotFoundException extends HabitException {
    public HabitNotFoundException(String name) {
        super(name);
    }
}