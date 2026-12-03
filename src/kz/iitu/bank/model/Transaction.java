package kz.iitu.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class Transaction implements Identifiable {

    public static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final String id;
    private final TransactionType type;
    private final String accountId;
    private final String counterpartyId;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final LocalDateTime timestamp;

    public Transaction(String id, TransactionType type, String accountId, String counterpartyId,
                       BigDecimal amount, BigDecimal balanceAfter, LocalDateTime timestamp) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.accountId = Objects.requireNonNull(accountId);
        this.counterpartyId = (counterpartyId == null || counterpartyId.isBlank()) ? "-" : counterpartyId;
        this.amount = Objects.requireNonNull(amount);
        this.balanceAfter = Objects.requireNonNull(balanceAfter);
        this.timestamp = Objects.requireNonNull(timestamp);
    }

    @Override
    public String getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getCounterpartyId() {
        return counterpartyId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public boolean isIncome() {
        return amount.signum() > 0;
    }

    @Override
    public String toString() {
        return String.format("%s | %-20s | %-9s | %14s | остаток %14s",
                timestamp.format(DISPLAY_FORMAT), type.getLabel(), counterpartyId,
                (amount.signum() > 0 ? "+" : "") + amount.toPlainString(), balanceAfter.toPlainString());
    }
}
