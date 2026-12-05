package com.habits.core.exceptions;

public class EmptyNameException extends HabitException {
    public EmptyNameException(String name) {
        super(name);
    }
}