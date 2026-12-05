package com.habits.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.habits.core.HabitData;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class HabitStorage {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static Path defaultPath() {
        return Path.of(System.getProperty("user.dir"), "habits.json");
    }

    public static HabitData emptyData() {
        return new HabitData();
    }

    public static HabitData load(Path path) throws StorageException {
        File file = path.toFile();
        if (!file.exists()) {
            return emptyData();
        }

        try {
            HabitData data = mapper.readValue(file, HabitData.class);
            if (data == null || data.getHabits() == null) {
                throw new StorageException(path + " no tiene la estructura esperada.");
            }
            return data;
        } catch (Exception e) {
            throw new StorageException(path + " no contiene JSON válido o no se pudo leer: " + e.getMessage(), e);
        }
    }

    public static void save(Path path, HabitData data) throws StorageException {
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            Path temporary = path.resolveSibling(path.getFileName().toString() + ".tmp");
            mapper.writeValue(temporary.toFile(), data);

            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (Exception e) {
            throw new StorageException("No se pudo escribir " + path + ": " + e.getMessage(), e);
        }
    }
}