package kz.iitu.bank.repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class FileStorage {

    public record LoadResult<T>(List<T> items, List<String> errors) {
    }

    private final Path dataDir;

    public FileStorage(Path dataDir) {
        this.dataDir = dataDir;
    }

    public Path getDataDir() {
        return dataDir;
    }

    public <T> void save(String fileName, Collection<T> items, CsvMapper<T> mapper) throws IOException {
        Files.createDirectories(dataDir);
        Path target = dataDir.resolve(fileName);
        Path temp = dataDir.resolve(fileName + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            writer.write(mapper.header());
            writer.newLine();
            for (T item : items) {
                writer.write(mapper.toCsv(item));
                writer.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public <T> LoadResult<T> load(String fileName, CsvMapper<T> mapper) throws IOException {
        Path file = dataDir.resolve(fileName);
        List<T> items = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        if (Files.notExists(file)) {
            return new LoadResult<>(items, errors); // первый запуск — это не ошибка
        }

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (lineNo == 1 || line.isBlank()) {
                    continue; // заголовок и пустые строки
                }
                try {
                    items.add(mapper.fromCsv(line));
                } catch (RuntimeException e) { // NumberFormat, DateTimeParse, IllegalArgument...
                    errors.add(fileName + ", строка " + lineNo + ": " + e.getMessage());
                }
            }
        }
        return new LoadResult<>(items, errors);
    }

    public void append(String fileName, String line) throws IOException {
        Files.createDirectories(dataDir);
        Files.writeString(dataDir.resolve(fileName), line + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
