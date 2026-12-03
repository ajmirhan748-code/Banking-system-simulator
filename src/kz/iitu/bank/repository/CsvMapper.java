package kz.iitu.bank.repository;

public interface CsvMapper<T> {

    String SEPARATOR = ";";

    String header();

    String toCsv(T item);

    /** @throws IllegalArgumentException если строка повреждена */
    T fromCsv(String line);

    static String[] split(String line, int expectedColumns) {
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != expectedColumns) {
            throw new IllegalArgumentException(
                    "ожидалось " + expectedColumns + " колонок, найдено " + parts.length);
        }
        return parts;
    }
}
