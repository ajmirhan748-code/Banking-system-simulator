package kz.iitu.bank.ui;

import kz.iitu.bank.exception.BankException;
import kz.iitu.bank.exception.InsufficientFundsException;
import kz.iitu.bank.model.Account;
import kz.iitu.bank.model.AccountFactory;
import kz.iitu.bank.model.AccountType;
import kz.iitu.bank.model.Customer;
import kz.iitu.bank.model.Transaction;
import kz.iitu.bank.service.AccountSorting;
import kz.iitu.bank.service.BankService;
import kz.iitu.bank.service.ReportService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConsoleMenu {

    @FunctionalInterface
    private interface Action {
        void run() throws BankException, IOException;
    }

    private record MenuItem(String title, Action action, boolean changesData) {
    }

    private static final String LINE = "-".repeat(100);

    private final BankService bank;
    private final ReportService reports;
    private final InputReader input;
    private final Map<Integer, MenuItem> items = new LinkedHashMap<>();

    public ConsoleMenu(BankService bank, ReportService reports, InputReader input) {
        this.bank = bank;
        this.reports = reports;
        this.input = input;
        items.put(1, new MenuItem("Зарегистрировать клиента", this::registerCustomer, true));
        items.put(2, new MenuItem("Открыть счёт", this::openAccount, true));
        items.put(3, new MenuItem("Пополнить счёт", this::deposit, true));
        items.put(4, new MenuItem("Снять деньги", this::withdraw, true));
        items.put(5, new MenuItem("Перевод между счетами", this::transfer, true));
        items.put(6, new MenuItem("Выписка по счёту", this::statement, false));
        items.put(7, new MenuItem("Список счетов (с сортировкой)", this::listAccounts, false));
        items.put(8, new MenuItem("Клиенты и поиск", this::searchCustomers, false));
        items.put(9, new MenuItem("Отчёты и статистика", this::showReports, false));
        items.put(10, new MenuItem("Закрыть месяц (проценты и комиссии)", this::monthEnd, true));
        items.put(11, new MenuItem("Сохранить данные", this::save, false));
    }

    public void run() {
        System.out.println("=== Симулятор банковской системы ===");
        boolean running = true;
        while (running) {
            printMenu();
            try {
                int choice = input.readInt("Ваш выбор: ", 0, items.size());
                if (choice == 0) {
                    running = false;
                    continue;
                }
                MenuItem item = items.get(choice);
                System.out.println(LINE);
                item.action().run();
                if (item.changesData()) {
                    bank.saveAll(); // автосохранение после каждой изменяющей операции
                }
            } catch (InsufficientFundsException e) {
                System.out.println("  ОТКАЗ: " + e.getMessage());
            } catch (BankException e) {
                System.out.println("  ОШИБКА: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("  НЕВЕРНЫЕ ДАННЫЕ: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("  ОШИБКА ФАЙЛА: " + e.getMessage());
            } catch (InputReader.InputClosedException e) {
                running = false;
            } finally {
                System.out.println(LINE);
            }
        }
        exit();
    }

    private void printMenu() {
        items.forEach((number, item) -> System.out.printf("%3d. %s%n", number, item.title()));
        System.out.println("  0. Выход");
    }

    private void exit() {
        try {
            bank.saveAll();
            System.out.println("Данные сохранены в " + bank.getStorage().getDataDir().toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Не удалось сохранить данные: " + e.getMessage());
        }
        System.out.println("До свидания!");
    }

    private void registerCustomer() {
        String name = input.readNonEmpty("ФИО: ");
        String phone = input.readNonEmpty("Телефон (+7XXXXXXXXXX): ");
        Customer c = bank.registerCustomer(name, phone);
        System.out.println("  Клиент зарегистрирован: " + c);
    }

    private void openAccount() throws BankException {
        printCustomers(bank.getAllCustomers());
        String customerId = input.readNonEmpty("id клиента: ").toUpperCase();
        bank.getCustomer(customerId); // сразу проверяем, чтобы не спрашивать лишнее

        AccountType[] types = AccountType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, types[i].getLabel());
        }
        AccountType type = types[input.readInt("Тип счёта: ", 1, types.length) - 1];

        List<BigDecimal> defaults = AccountFactory.defaultParams(type);
        List<String> names = switch (type) {
            case CHECKING -> List.of("Овердрафт", "Месячная комиссия");
            case SAVINGS -> List.of("Ставка, % годовых");
            case CREDIT -> List.of("Ставка, % годовых", "Кредитный лимит");
        };
        List<BigDecimal> params = new ArrayList<>();
        for (int i = 0; i < defaults.size(); i++) {
            params.add(input.readAmountOrDefault(names.get(i), defaults.get(i)));
        }
        BigDecimal initial = input.readAmountOrDefault("Начальный взнос", BigDecimal.ZERO);

        Account account = bank.openAccount(customerId, type, initial, params);
        System.out.println("  Счёт открыт: " + account);
    }

    private void deposit() throws BankException {
        String id = readAccountId("Номер счёта: ");
        BigDecimal amount = input.readAmount("Сумма пополнения: ");
        Transaction t = bank.deposit(id, amount);
        System.out.println("  Готово. Баланс: " + t.getBalanceAfter().toPlainString());
    }

    private void withdraw() throws BankException {
        String id = readAccountId("Номер счёта: ");
        System.out.println("  Доступно: " + bank.getAccount(id).getAvailableFunds().toPlainString());
        BigDecimal amount = input.readAmount("Сумма снятия: ");
        Transaction t = bank.withdraw(id, amount);
        System.out.println("  Готово. Баланс: " + t.getBalanceAfter().toPlainString());
    }

    private void transfer() throws BankException {
        String from = readAccountId("Со счёта: ");
        String to = readAccountId("На счёт: ");
        BigDecimal amount = input.readAmount("Сумма перевода: ");
        bank.transfer(from, to, amount);
        System.out.println("  Перевод выполнен. Баланс " + from + ": "
                + bank.getAccount(from).getBalance().toPlainString());
    }

    private void statement() throws BankException {
        String id = readAccountId("Номер счёта: ");
        LocalDate from = input.readDateOrDefault("С даты", LocalDate.now().minusMonths(1));
        LocalDate to = input.readDateOrDefault("По дату", LocalDate.now());
        Account account = bank.getAccount(id);
        List<Transaction> rows = bank.getStatement(id, from, to);

        System.out.println("ВЫПИСКА: " + account);
        System.out.println("Период: " + from.format(InputReader.DATE) + " — " + to.format(InputReader.DATE)
                + ", операций: " + rows.size());
        rows.forEach(System.out::println);
        Map<Boolean, BigDecimal> totals = reports.incomeAndExpense(id);
        System.out.println("За всё время — приход: " + totals.get(true).toPlainString()
                + ", расход: " + totals.get(false).toPlainString());
    }

    private void listAccounts() {
        System.out.println("  1. По номеру (Comparable)  2. По балансу  3. По владельцу  4. По типу");
        Comparator<Account> order = switch (input.readInt("Сортировка: ", 1, 4)) {
            case 2 -> AccountSorting.BY_BALANCE_DESC;
            case 3 -> AccountSorting.BY_OWNER_THEN_NUMBER;
            case 4 -> AccountSorting.BY_TYPE_THEN_BALANCE;
            default -> AccountSorting.BY_NUMBER;
        };
        List<Account> list = bank.getAllAccounts();
        list.sort(order);
        if (list.isEmpty()) {
            System.out.println("  Счетов пока нет.");
        }
        list.forEach(System.out::println);
    }

    private void searchCustomers() {
        String query = input.readLine("Часть имени или телефона (Enter — все клиенты): ");
        List<Customer> found = reports.searchCustomers(query);
        printCustomers(found);
        found.forEach(c -> System.out.println("   " + c.getId() + " — капитал: "
                + reports.netWorthOf(c.getId()).toPlainString() + ", счета: " + c.getAccountIds()));
    }

    private void showReports() {
        System.out.println("Остатки по типам счетов:");
        reports.totalBalanceByType().forEach((type, sum) ->
                System.out.printf("  %-15s %15s  (счетов: %d)%n", type.getLabel(), sum.toPlainString(),
                        reports.accountCountByType().get(type)));

        System.out.println("Топ-3 счёта по балансу:");
        ReportService.topN(bank.getAllAccounts(), AccountSorting.BY_BALANCE_DESC, 3)
                .forEach(a -> System.out.println("  " + a));

        System.out.println("Должники:");
        Map<String, BigDecimal> debtors = reports.debtorsByDebt();
        if (debtors.isEmpty()) {
            System.out.println("  нет");
        }
        debtors.forEach((who, debt) -> System.out.println("  " + who + ": " + debt.toPlainString()));

        System.out.println("Операции по типам:");
        reports.operationsByType().forEach((type, count) ->
                System.out.printf("  %-20s %d%n", type.getLabel(), count));

        reports.largestTransaction().ifPresent(t -> System.out.println("Крупнейшая операция: " + t));
    }

    private void monthEnd() {
        if (!input.confirm("Начислить проценты и списать комиссии по всем счетам?")) {
            System.out.println("  Отменено.");
            return;
        }
        int changed = bank.runMonthEnd();
        System.out.println("  Месяц закрыт. Изменено счетов: " + changed);
    }

    private void save() throws IOException {
        bank.saveAll();
        System.out.println("  Сохранено в " + bank.getStorage().getDataDir().toAbsolutePath());
    }

    private String readAccountId(String prompt) {
        return input.readNonEmpty(prompt).toUpperCase();
    }

    private void printCustomers(List<Customer> list) {
        if (list.isEmpty()) {
            System.out.println("  Клиенты не найдены.");
        }
        list.forEach(c -> System.out.println("  " + c));
    }
}
