package kz.iitu.bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public abstract class InterestBearingAccount extends Account {

    private static final BigDecimal MONTHS_IN_YEAR = new BigDecimal("12");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final BigDecimal annualRatePercent;

    protected InterestBearingAccount(String id, String ownerId, BigDecimal initialBalance,
                                     LocalDate openedOn, BigDecimal annualRatePercent) {
        super(id, ownerId, initialBalance, openedOn); // цепочка конструкторов
        if (annualRatePercent == null
                || annualRatePercent.signum() < 0
                || annualRatePercent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("Ставка должна быть от 0 до 100%");
        }
        this.annualRatePercent = annualRatePercent;
    }

    protected abstract BigDecimal interestBase();

    @Override
    public final BigDecimal applyMonthEnd() {
        BigDecimal interest = interestBase()
                .multiply(annualRatePercent)
                .divide(HUNDRED.multiply(MONTHS_IN_YEAR), SCALE, RoundingMode.HALF_UP);
        if (interest.signum() != 0) {
            adjustBalance(interest);
        }
        return interest;
    }

    public BigDecimal getAnnualRatePercent() {
        return annualRatePercent;
    }
}
