package com.habits;

import com.habits.cli.HabitsCLI;
import picocli.CommandLine;

public class Main {
    public static void main(String[] args) {
        int exitCode = new CommandLine(new HabitsCLI()).execute(args);
        System.exit(exitCode);
    }
}