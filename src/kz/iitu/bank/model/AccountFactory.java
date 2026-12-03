package kz.iitu.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class AccountFactory {

    public static final BigDecimal DEFAULT_SAVINGS_RATE = new BigDecimal("12.00");
    public static final BigDecimal DEFAULT_CREDIT_RATE = new BigDecimal("24.00");
    public static final BigDecimal DEFAULT_CREDIT_LIMIT = new BigDecimal("500000.00");
    public static final BigDecimal DEFAULT_OVERDRAFT = new BigDecimal("20000.00");
    public static final BigDecimal DEFAULT_MONTHLY_FEE = new BigDecimal("500.00");

    private AccountFactory() {
    }

    public static Account create(AccountType type, String id, String ownerId, BigDecimal balance,
                                 LocalDate openedOn, List<BigDecimal> params) {
        return switch (type) {
            case CHECKING -> new CheckingAccount(id, ownerId, balance, openedOn,
                    param(params, 0, type), param(params, 1, type));
            case SAVINGS -> new SavingsAccount(id, ownerId, balance, openedOn,
                    param(params, 0, type));
            case CREDIT -> new CreditAccount(id, ownerId, balance, openedOn,
                    param(params, 0, type), param(params, 1, type));
        };
    }

    public static List<BigDecimal> defaultParams(AccountType type) {
        return switch (type) {
            case CHECKING -> List.of(DEFAULT_OVERDRAFT, DEFAULT_MONTHLY_FEE);
            case SAVINGS -> List.of(DEFAULT_SAVINGS_RATE);
            case CREDIT -> List.of(DEFAULT_CREDIT_RATE, DEFAULT_CREDIT_LIMIT);
        };
    }

    private static BigDecimal param(List<BigDecimal> params, int index, AccountType type) {
        if (params == null || params.size() <= index || params.get(index) == null) {
            throw new IllegalArgumentException("Не хватает параметра #" + (index + 1) + " для счёта " + type);
        }
        return params.get(index);
    }
}
