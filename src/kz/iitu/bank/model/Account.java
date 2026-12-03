package kz.iitu.bank.model;

import kz.iitu.bank.exception.InsufficientFundsException;
import kz.iitu.bank.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public abstract class Account implements Identifiable, Comparable<Account> {


    public static final BigDecimal MAX_OPERATION = new BigDecimal("100000000");
    public static final int SCALE = 2;

    private final String id;
    private final String ownerId;
    private final LocalDate openedOn;
    private BigDecimal balance;

    protected Account(String id, String ownerId, BigDecimal initialBalance, LocalDate openedOn) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id счёта не может быть пустым");
        }
        if (ownerId == null || ownerId.isBlank()) {
            throw new IllegalArgumentException("У счёта должен быть владелец");
        }
        this.id = id;
        this.ownerId = ownerId;
        this.balance = round(Objects.requireNonNull(initialBalance, "баланс не может быть null"));
        this.openedOn = Objects.requireNonNull(openedOn, "дата открытия не может быть null");
    }

    public abstract BigDecimal getAvailableFunds();

    public abstract AccountType getType();


    public abstract BigDecimal applyMonthEnd();

    public abstract String getDetails();


    public abstract List<BigDecimal> getParameters();

    // ---------- Общая логика для всех счетов ----------

    public void deposit(BigDecimal amount) throws InvalidAmountException {
        validateAmount(amount);
        balance = round(balance.add(amount));
    }

    public void withdraw(BigDecimal amount) throws InvalidAmountException, InsufficientFundsException {
        validateAmount(amount);
        BigDecimal available = getAvailableFunds(); // полиморфный вызов
        if (amount.compareTo(available) > 0) {
            throw new InsufficientFundsException(id, amount, available);
        }
        balance = round(balance.subtract(amount));
    }

    protected void adjustBalance(BigDecimal delta) {
        balance = round(balance.add(delta));
    }

    public static void validateAmount(BigDecimal amount) throws InvalidAmountException {
        if (amount == null) {
            throw new InvalidAmountException("Сумма не указана");
        }
        if (amount.signum() <= 0) {
            throw new InvalidAmountException("Сумма должна быть больше нуля: " + amount);
        }
        if (amount.compareTo(MAX_OPERATION) > 0) {
            throw new InvalidAmountException("Сумма больше лимита операции " + MAX_OPERATION);
        }
        if (amount.stripTrailingZeros().scale() > SCALE) {
            throw new InvalidAmountException("Не больше двух знаков после запятой: " + amount);
        }
    }

    protected static BigDecimal round(BigDecimal value) {
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }

    // ---------- Геттеры (сеттеров нет: баланс меняется только через операции) ----------

    @Override
    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public BigDecimal getDebt() {
        return round(balance.min(BigDecimal.ZERO).negate());
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }

    public int compareTo(Account other) {
        return this.id.compareTo(other.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account)) return false;
        return id.equals(((Account) o).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%-9s | %-15s | владелец %-6s | баланс %15s | %s",
                id, getType().getLabel(), ownerId, balance.toPlainString(), getDetails());
    }
}
