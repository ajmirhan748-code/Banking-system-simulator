package kz.iitu.bank.app;

import kz.iitu.bank.exception.BankException;
import kz.iitu.bank.model.Account;
import kz.iitu.bank.model.Customer;
import kz.iitu.bank.model.Transaction;
import kz.iitu.bank.repository.FileStorage;
import kz.iitu.bank.repository.InMemoryRepository;
import kz.iitu.bank.repository.Repository;
import kz.iitu.bank.service.AuditLogListener;
import kz.iitu.bank.service.BankService;
import kz.iitu.bank.service.LargeOperationAlert;
import kz.iitu.bank.service.ReportService;
import kz.iitu.bank.ui.ConsoleMenu;
import kz.iitu.bank.ui.InputReader;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Path dataDir = Path.of(args.length > 0 ? args[0] : "data");

        Repository<Customer> customers = new InMemoryRepository<>();
        Repository<Account> accounts = new InMemoryRepository<>();
        Repository<Transaction> transactions = new InMemoryRepository<>();
        FileStorage storage = new FileStorage(dataDir);

        BankService bank = new BankService(customers, accounts, transactions, storage);
        ReportService reports = new ReportService(bank);

        loadData(bank);

        // Наблюдатели подписываются ПОСЛЕ загрузки и демо-данных
        bank.addListener(new AuditLogListener(storage));
        bank.addListener(new LargeOperationAlert(new BigDecimal("1000000")));

        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(bank, reports, new InputReader(scanner)).run();
        }
    }

    private static void loadData(BankService bank) {
        try {
            List<String> warnings = bank.loadAll();
            if (!warnings.isEmpty()) {
                System.out.println("Внимание: при загрузке пропущены повреждённые строки:");
                warnings.forEach(w -> System.out.println("  - " + w));
            }
            if (bank.getAllCustomers().isEmpty()) {
                DemoData.fill(bank);
                bank.saveAll();
                System.out.println("Данных не найдено — созданы демонстрационные клиенты и счета.");
            } else {
                System.out.printf("Загружено: клиентов %d, счетов %d, операций %d%n",
                        bank.getAllCustomers().size(), bank.getAllAccounts().size(),
                        bank.getAllTransactions().size());
            }
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файлы данных (" + e.getMessage() + "). Старт с пустым банком.");
        } catch (BankException e) {
            System.out.println("Ошибка демо-данных: " + e.getMessage());
        }
    }
}
