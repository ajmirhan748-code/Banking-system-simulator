package kz.iitu.bank.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputReader {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
    }

    public String readNonEmpty(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("  Значение не может быть пустым.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String value = readLine(prompt);
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.printf("  Введите число от %d до %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  Это не целое число: \"" + value + "\"");
            }
        }
    }
    public BigDecimal readAmount(String prompt) {
        while (true) {
            String value = readLine(prompt).replace(" ", "").replace(',', '.');
            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                System.out.println("  Неверная сумма: \"" + value + "\". Пример: 15000.50");
            }
        }
    }
    public BigDecimal readAmountOrDefault(String prompt, BigDecimal defaultValue) {
        while (true) {
            String value = readLine(prompt + " [Enter = " + defaultValue.toPlainString() + "]: ")
                    .replace(" ", "").replace(',', '.');
            if (value.isEmpty()) {
                return defaultValue;
            }
            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                System.out.println("  Неверное число: \"" + value + "\"");
            }
        }
    }
    public LocalDate readDateOrDefault(String prompt, LocalDate defaultValue) {
        while (true) {
            String value = readLine(prompt + " [Enter = " + defaultValue.format(DATE) + "]: ");
            if (value.isEmpty()) {
                return defaultValue;
            }
            try {
                return LocalDate.parse(value, DATE);
            } catch (DateTimeParseException e) {
                System.out.println("  Неверная дата. Формат: дд.мм.гггг");
            }
        }
    }

    public boolean confirm(String prompt) {
        String answer = readLine(prompt + " (д/н): ").toLowerCase();
        return answer.startsWith("д") || answer.startsWith("y");
    }

    public static class InputClosedException extends RuntimeException {

        private static final long serialVersionUID = 1L;
        public InputClosedException() {
            super("Ввод закрыт");
        }
    }
}
