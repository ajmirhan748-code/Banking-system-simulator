package kz.iitu.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SavingsAccount extends InterestBearingAccount {

    public SavingsAccount(String id, String ownerId, BigDecimal initialBalance,
                          LocalDate openedOn, BigDecimal annualRatePercent) {
        super(id, ownerId, initialBalance, openedOn, annualRatePercent);
        if (initialBalance.signum() < 0) {
            throw new IllegalArgumentException("Баланс сберегательного счёта не может быть отрицательным");
        }
    }

    @Override
    public BigDecimal getAvailableFunds() {
        return getBalance();
    }

    @Override
    protected BigDecimal interestBase() {
        return getBalance().max(BigDecimal.ZERO);
    }

    @Override
    public AccountType getType() {
        return AccountType.SAVINGS;
    }

    /** [годовая ставка] */
    @Override
    public List<BigDecimal> getParameters() {
        return List.of(getAnnualRatePercent());
    }

    @Override
    public String getDetails() {
        return "ставка " + getAnnualRatePercent() + "% годовых";
    }
}
