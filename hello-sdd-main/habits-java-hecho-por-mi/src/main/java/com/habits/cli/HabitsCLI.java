package com.habits.cli;

import com.habits.core.*;
import com.habits.core.exceptions.*;
import com.habits.storage.*;
import picocli.CommandLine;
import picocli.CommandLine.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;

@Command(
    name = "habits",
    description = "Registra hábitos de estudio y consulta tus rachas.",
    mixinStandardHelpOptions = true,
    subcommands = {
        HabitsCLI.AddCommand.class,
        HabitsCLI.DoneCommand.class,
        HabitsCLI.ListCommand.class
    }
)
public class HabitsCLI implements Runnable {

    public static int EXIT_OK = 0;
    public static int EXIT_ERROR = 1;

    private static String days(int count) {
        return count == 1 ? "1 día" : count + " días";
    }

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    @Command(name = "add", description = "crea un hábito")
    public static class AddCommand implements Callable<Integer> {
        @Parameters(paramLabel = "nombre", description = "nombre del hábito")
        private String nombre;

        @Override
        public Integer call() {
            return executeCommand((data, today) -> {
                try {
                    HabitCore.addHabit(data, nombre, today);
                    System.out.println("Hábito creado: \"" + nombre.trim() + "\".");
                    return new CommandResult(EXIT_OK, true);
                } catch (EmptyNameException e) {
                    System.err.println("El nombre del hábito no puede estar vacío.");
                    return new CommandResult(EXIT_ERROR, false);
                } catch (DuplicateHabitException e) {
                    System.err.println("Ya existe un hábito llamado \"" + e.getMessage() + "\".");
                    return new CommandResult(EXIT_ERROR, false);
                } catch (HabitException e) {
                    System.err.println("Error: " + e.getMessage());
                    return new CommandResult(EXIT_ERROR, false);
                }
            });
        }
    }

    @Command(name = "done", description = "marca el hábito como hecho hoy")
    public static class DoneCommand implements Callable<Integer> {
        @Parameters(paramLabel = "nombre", description = "nombre del hábito")
        private String nombre;

        @Override
        public Integer call() {
            return executeCommand((data, today) -> {
                try {
                    HabitCore.MarkDoneResult res = HabitCore.markDone(data, nombre, today);

                    Habit target = data.getHabits().stream()
                            .filter(h -> HabitCore.normalize(h.getName()).equals(HabitCore.normalize(nombre)))
                            .findFirst().orElseThrow();

                    int current = HabitCore.streak(target.getCompletions(), today);

                    if (res.alreadyDone) {
                        System.out.println("\"" + target.getName() + "\" ya estaba hecho hoy (racha: " + days(current) + ").");
                    } else {
                        System.out.println("¡Hecho! \"" + target.getName() + "\" completado hoy (racha: " + days(current) + ").");
                    }

                    return new CommandResult(EXIT_OK, !res.alreadyDone);
                } catch (HabitNotFoundException e) {
                    System.err.println("No existe ningún hábito llamado \"" + e.getMessage() + "\". Consulta tus hábitos con: habits list");
                    return new CommandResult(EXIT_ERROR, false);
                } catch (HabitException e) {
                    System.err.println("Error: " + e.getMessage());
                    return new CommandResult(EXIT_ERROR, false);
                }
            });
        }
    }

    @Command(name = "list", description = "lista los hábitos con su racha actual")
    public static class ListCommand implements Callable<Integer> {
        @Override
        public Integer call() {
            return executeCommand((data, today) -> {
                List<HabitCore.HabitRow> rows = HabitCore.listHabits(data, today);
                if (rows.isEmpty()) {
                    System.out.println("Todavía no tienes hábitos. Crea el primero con: habits add \"nombre\"");
                    return new CommandResult(EXIT_OK, false);
                }

                int maxWidth = rows.stream().mapToInt(r -> r.name.length()).max().orElse(0);
                for (HabitCore.HabitRow row : rows) {
                    System.out.println(String.format("%-" + maxWidth + "s  racha: %s", row.name, days(row.streak)));
                }
                return new CommandResult(EXIT_OK, false);
            });
        }
    }

    private static class CommandResult {
        final int code;
        final boolean changed;
        CommandResult(int code, boolean changed) {
            this.code = code;
            this.changed = changed;
        }
    }

    @FunctionalInterface
    private interface CommandAction {
        CommandResult execute(HabitData data, LocalDate today) throws Exception;
    }

    private static int executeCommand(CommandAction action) {
        Path dataPath = HabitStorage.defaultPath();
        LocalDate today = LocalDate.now();
        HabitData data;

        try {
            data = HabitStorage.load(dataPath);
        } catch (StorageException e) {
            System.err.println("El archivo de datos está corrupto: " + dataPath + "\nNo se ha modificado nada. Revísalo o bórralo para empezar de cero.");
            return EXIT_ERROR;
        }

        try {
            CommandResult result = action.execute(data, today);
            if (result.changed) {
                try {
                    HabitStorage.save(dataPath, data);
                } catch (StorageException e) {
                    System.err.println("No se pudieron guardar los cambios: " + e.getMessage());
                    return EXIT_ERROR;
                }
            }
            return result.code;
        } catch (Exception e) {
            System.err.println("Error no esperado: " + e.getMessage());
            return EXIT_ERROR;
        }
    }
}