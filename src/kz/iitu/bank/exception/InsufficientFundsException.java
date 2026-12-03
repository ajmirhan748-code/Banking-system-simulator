package kz.iitu.bank.exception;

import java.math.BigDecimal;


public class InsufficientFundsException extends BankException {

    private static final long serialVersionUID = 1L;

    private final BigDecimal requested;
    private final BigDecimal available;

    public InsufficientFundsException(String accountId, BigDecimal requested, BigDecimal available) {
        super("Недостаточно средств на счёте " + accountId
                + ": запрошено " + requested + ", доступно " + available);
        this.requested = requested;
        this.available = available;
    }

    public BigDecimal getRequested() {
        return requested;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
