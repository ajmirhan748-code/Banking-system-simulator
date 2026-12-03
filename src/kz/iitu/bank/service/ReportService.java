package kz.iitu.bank.service;

import kz.iitu.bank.exception.AccountNotFoundException;
import kz.iitu.bank.model.Account;
import kz.iitu.bank.model.AccountType;
import kz.iitu.bank.model.Customer;
import kz.iitu.bank.model.Transaction;
import kz.iitu.bank.model.TransactionType;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ReportService {

    private final BankService bank;

    public ReportService(BankService bank) {
        this.bank = bank;
    }

    public static <T> List<T> topN(Collection<T> items, Comparator<? super T> comparator, int n) {
        return items.stream()
                .sorted(comparator)
                .limit(n)
                .toList();
    }

    public Map<AccountType, BigDecimal> totalBalanceByType() {
        return bank.getAllAccounts().stream()
                .collect(Collectors.groupingBy(
                        Account::getType,
                        () -> new EnumMap<>(AccountType.class),
                        Collectors.reducing(BigDecimal.ZERO, Account::getBalance, BigDecimal::add)));
    }

    public Map<AccountType, Long> accountCountByType() {
        return bank.getAllAccounts().stream()
                .collect(Collectors.groupingBy(Account::getType,
                        () -> new EnumMap<>(AccountType.class), Collectors.counting()));
    }

    public Map<String, BigDecimal> debtorsByDebt() {
        Map<String, BigDecimal> debtByOwner = bank.getAllAccounts().stream()
                .filter(a -> a.getDebt().signum() > 0)
                .collect(Collectors.groupingBy(Account::getOwnerId,
                        Collectors.reducing(BigDecimal.ZERO, Account::getDebt, BigDecimal::add)));

        return debtByOwner.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        e -> e.getKey() + " " + customerName(e.getKey()),
                        Map.Entry::getValue,
                        (x, y) -> x,
                        LinkedHashMap::new));
    }

    public List<Customer> searchCustomers(String query) {
        String q = query.trim().toLowerCase();
        return bank.getAllCustomers().stream()
                .filter(c -> c.getFullName().toLowerCase().contains(q) || c.getPhone().contains(q))
                .sorted(Comparator.comparing(Customer::getFullName))
                .toList();
    }

    public Map<Boolean, BigDecimal> incomeAndExpense(String accountId) throws AccountNotFoundException {
        bank.getAccount(accountId);
        return bank.getAllTransactions().stream()
                .filter(t -> t.getAccountId().equals(accountId))
                .collect(Collectors.partitioningBy(Transaction::isIncome,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
    }

    public Map<TransactionType, Long> operationsByType() {
        return bank.getAllTransactions().stream()
                .collect(Collectors.groupingBy(Transaction::getType, TreeMap::new, Collectors.counting()));
    }

    public Optional<Transaction> largestTransaction() {
        return bank.getAllTransactions().stream()
                .max(Comparator.comparing(t -> t.getAmount().abs()));
    }

    public BigDecimal netWorthOf(String customerId) {
        return bank.getAccountsOf(customerId).stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String customerName(String id) {
        return bank.getAllCustomers().stream()
                .filter(c -> c.getId().equals(id))
                .map(Customer::getFullName)
                .findFirst()
                .orElse("?");
    }
}
