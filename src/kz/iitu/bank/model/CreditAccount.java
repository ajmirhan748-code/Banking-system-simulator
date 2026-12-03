package kz.iitu.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CreditAccount extends InterestBearingAccount {

    private final BigDecimal creditLimit;

    public CreditAccount(String id, String ownerId, BigDecimal initialBalance, LocalDate openedOn,
                         BigDecimal annualRatePercent, BigDecimal creditLimit) {
        super(id, ownerId, initialBalance, openedOn, annualRatePercent);
        if (creditLimit == null || creditLimit.signum() <= 0) {
            throw new IllegalArgumentException("Кредитный лимит должен быть больше нуля");
        }
        if (initialBalance.add(creditLimit).signum() < 0) {
            throw new IllegalArgumentException("Долг превышает кредитный лимит");
        }
        this.creditLimit = round(creditLimit);
    }

    @Override
    public BigDecimal getAvailableFunds() {
        return getBalance().add(creditLimit);
    }

    @Override
    protected BigDecimal interestBase() {
        return getBalance().min(BigDecimal.ZERO);
    }

    @Override
    public AccountType getType() {
        return AccountType.CREDIT;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    @Override
    public List<BigDecimal> getParameters() {
        return List.of(getAnnualRatePercent(), creditLimit);
    }

    @Override
    public String getDetails() {
        return "лимит " + creditLimit.toPlainString() + ", ставка " + getAnnualRatePercent()
                + "%, долг " + getDebt().toPlainString();
    }
}

