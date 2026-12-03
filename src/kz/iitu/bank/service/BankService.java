package kz.iitu.bank.service;

import kz.iitu.bank.exception.AccountNotFoundException;
import kz.iitu.bank.exception.BankException;
import kz.iitu.bank.exception.InsufficientFundsException;
import kz.iitu.bank.exception.InvalidAmountException;
import kz.iitu.bank.model.Account;
import kz.iitu.bank.model.AccountFactory;
import kz.iitu.bank.model.AccountType;
import kz.iitu.bank.model.Customer;
import kz.iitu.bank.model.Identifiable;
import kz.iitu.bank.model.Transaction;
import kz.iitu.bank.model.TransactionType;
import kz.iitu.bank.repository.AccountCsvMapper;
import kz.iitu.bank.repository.CustomerCsvMapper;
import kz.iitu.bank.repository.FileStorage;
import kz.iitu.bank.repository.Repository;
import kz.iitu.bank.repository.TransactionCsvMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BankService {

    private static final String CUSTOMERS_FILE = "customers.csv";
    private static final String ACCOUNTS_FILE = "accounts.csv";
    private static final String TRANSACTIONS_FILE = "transactions.csv";

    private final Repository<Customer> customers;
    private final Repository<Account> accounts;
    private final Repository<Transaction> transactions;
    private final FileStorage storage;
    private final List<TransactionListener> listeners = new ArrayList<>();

    public BankService(Repository<Customer> customers, Repository<Account> accounts,
                       Repository<Transaction> transactions, FileStorage storage) {
        this.customers = customers;
        this.accounts = accounts;
        this.transactions = transactions;
        this.storage = storage;
    }

    public void addListener(TransactionListener listener) {
        listeners.add(listener);
    }

    public Customer registerCustomer(String fullName, String phone) {
        Customer customer = new Customer(nextId("C", customers, 3), fullName, phone);
        customers.save(customer);
        return customer;
    }

    public Account openAccount(String customerId, AccountType type, BigDecimal initialDeposit,
                               List<BigDecimal> params) throws BankException {
        Customer owner = getCustomer(customerId);
        if (initialDeposit.signum() < 0) {
            throw new InvalidAmountException("Начальный взнос не может быть отрицательным");
        }
        Account account = AccountFactory.create(type, nextId("ACC", accounts, 4), owner.getId(),
                BigDecimal.ZERO, LocalDate.now(), params);
        accounts.save(account);
        owner.addAccount(account.getId());
        if (initialDeposit.signum() > 0) {
            deposit(account.getId(), initialDeposit);
        }
        return account;
    }

    public Customer getCustomer(String id) throws AccountNotFoundException {
        return customers.findById(id).orElseThrow(() -> new AccountNotFoundException("клиент " + id));
    }

    public Account getAccount(String id) throws AccountNotFoundException {
        return accounts.findById(id).orElseThrow(() -> new AccountNotFoundException("счёт " + id));
    }

    public List<Customer> getAllCustomers() {
        return customers.findAll();
    }

    public List<Account> getAllAccounts() {
        return accounts.findAll();
    }

    public List<Transaction> getAllTransactions() {
        return transactions.findAll();
    }

    public List<Account> getAccountsOf(String customerId) {
        return accounts.findBy(a -> a.getOwnerId().equals(customerId));
    }


    public Transaction deposit(String accountId, BigDecimal amount) throws BankException {
        Account account = getAccount(accountId);
        account.deposit(amount);
        return record(TransactionType.DEPOSIT, account, null, amount);
    }

    public Transaction withdraw(String accountId, BigDecimal amount) throws BankException {
        Account account = getAccount(accountId);
        account.withdraw(amount); // может бросить InsufficientFundsException
        return record(TransactionType.WITHDRAWAL, account, null, amount.negate());
    }

    public void transfer(String fromId, String toId, BigDecimal amount)
            throws AccountNotFoundException, InsufficientFundsException, InvalidAmountException, BankException {
        if (fromId.equals(toId)) {
            throw new BankException("Нельзя перевести деньги на тот же самый счёт");
        }
        Account from = getAccount(fromId);
        Account to = getAccount(toId);
        from.withdraw(amount);
        to.deposit(amount);
        record(TransactionType.TRANSFER_OUT, from, toId, amount.negate());
        record(TransactionType.TRANSFER_IN, to, fromId, amount);
    }

    public int runMonthEnd() {
        int changed = 0;
        for (Account account : accounts.findAll()) {
            BigDecimal delta = account.applyMonthEnd();
            if (delta.signum() != 0) {
                TransactionType type = isFee(account, delta) ? TransactionType.FEE : TransactionType.INTEREST;
                record(type, account, null, delta);
                changed++;
            }
        }
        return changed;
    }

    private boolean isFee(Account account, BigDecimal delta) {
        return account.getType() == AccountType.CHECKING && delta.signum() < 0;
    }

    public List<Transaction> getStatement(String accountId, LocalDate from, LocalDate to)
            throws AccountNotFoundException {
        getAccount(accountId); // проверка, что счёт существует
        return transactions.findAll().stream()
                .filter(t -> t.getAccountId().equals(accountId))
                .filter(t -> !t.getTimestamp().toLocalDate().isBefore(from))
                .filter(t -> !t.getTimestamp().toLocalDate().isAfter(to))
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .toList();
    }

    private Transaction record(TransactionType type, Account account, String counterparty, BigDecimal amount) {
        Transaction t = new Transaction(nextId("T", transactions, 6), type, account.getId(), counterparty,
                amount.setScale(Account.SCALE, RoundingMode.HALF_UP), account.getBalance(),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        transactions.save(t);
        listeners.forEach(listener -> listener.onTransaction(t)); // уведомляем наблюдателей
        return t;
    }

    private <T extends Identifiable> String nextId(String prefix, Repository<T> repo, int width) {
        int max = repo.findAll().stream()
                .map(Identifiable::getId)
                .filter(id -> id.startsWith(prefix))
                .map(id -> id.substring(prefix.length()))
                .filter(num -> num.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(prefix.equals("ACC") ? 1000 : 0);
        return prefix + String.format("%0" + width + "d", max + 1);
    }

    public void saveAll() throws IOException {
        storage.save(CUSTOMERS_FILE, customers.findAll(), new CustomerCsvMapper());
        storage.save(ACCOUNTS_FILE, accounts.findAll(), new AccountCsvMapper());
        storage.save(TRANSACTIONS_FILE, transactions.findAll(), new TransactionCsvMapper());
    }

    public List<String> loadAll() throws IOException {
        List<String> warnings = new ArrayList<>();

        FileStorage.LoadResult<Customer> c = storage.load(CUSTOMERS_FILE, new CustomerCsvMapper());
        c.items().forEach(customers::save);
        warnings.addAll(c.errors());

        FileStorage.LoadResult<Account> a = storage.load(ACCOUNTS_FILE, new AccountCsvMapper());
        warnings.addAll(a.errors());
        for (Account account : a.items()) {
            var owner = customers.findById(account.getOwnerId());
            if (owner.isPresent()) {
                accounts.save(account);
                owner.get().addAccount(account.getId());
            } else {
                warnings.add("счёт " + account.getId() + " пропущен: нет клиента " + account.getOwnerId());
            }
        }

        FileStorage.LoadResult<Transaction> t = storage.load(TRANSACTIONS_FILE, new TransactionCsvMapper());
        t.items().forEach(transactions::save);
        warnings.addAll(t.errors());
        return warnings;
    }

    public FileStorage getStorage() {
        return storage;
    }
}
