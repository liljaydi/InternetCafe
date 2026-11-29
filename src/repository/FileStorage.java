package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

// the only class that touches the disk. Files live in the "data" folder
final class FileStorage {
    private static final Path DIR = Paths.get("data");

    private FileStorage() {}

    // returns an empty list if the file does not exist yet (first run)
    static List<String> readLines(String fileName) {
        Path file = DIR.resolve(fileName);
        try {
            if (!Files.exists(file)) return new ArrayList<>();
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException("Could not read " + file + ".", e);
        }
    }

    // writes to a temporary file first, so a failed save can't wreck the old file
    static void writeLines(String fileName, List<String> lines) {
        Path file = DIR.resolve(fileName);
        Path temp = DIR.resolve(fileName + ".tmp");
        try {
            Files.createDirectories(DIR);
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Could not save " + file + ".", e);
        }
    }
}