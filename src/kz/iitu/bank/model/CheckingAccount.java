package kz.iitu.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public class CheckingAccount extends Account {

    public static final BigDecimal FREE_SERVICE_THRESHOLD = new BigDecimal("50000.00");

    private final BigDecimal overdraftLimit;
    private final BigDecimal monthlyFee;

    public CheckingAccount(String id, String ownerId, BigDecimal initialBalance, LocalDate openedOn,
                           BigDecimal overdraftLimit, BigDecimal monthlyFee) {
        super(id, ownerId, initialBalance, openedOn);
        if (overdraftLimit == null || overdraftLimit.signum() < 0) {
            throw new IllegalArgumentException("Овердрафт не может быть отрицательным");
        }
        if (monthlyFee == null || monthlyFee.signum() < 0) {
            throw new IllegalArgumentException("Комиссия не может быть отрицательной");
        }
        if (initialBalance.add(overdraftLimit).signum() < 0) {
            throw new IllegalArgumentException("Баланс ниже допустимого овердрафта");
        }
        this.overdraftLimit = round(overdraftLimit);
        this.monthlyFee = round(monthlyFee);
    }

    @Override
    public BigDecimal getAvailableFunds() {
        return getBalance().add(overdraftLimit);
    }

    @Override
    public BigDecimal applyMonthEnd() {
        if (getBalance().compareTo(FREE_SERVICE_THRESHOLD) >= 0 || monthlyFee.signum() == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal fee = monthlyFee.negate();
        adjustBalance(fee);
        return fee;
    }

    @Override
    public AccountType getType() {
        return AccountType.CHECKING;
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    @Override
    public List<BigDecimal> getParameters() {
        return List.of(overdraftLimit, monthlyFee);
    }

    @Override
    public String getDetails() {
        return "овердрафт " + overdraftLimit.toPlainString() + ", комиссия " + monthlyFee.toPlainString();
    }
}
