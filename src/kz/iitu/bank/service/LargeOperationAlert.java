package kz.iitu.bank.service;

import kz.iitu.bank.model.Transaction;

import java.math.BigDecimal;

public class LargeOperationAlert implements TransactionListener {

    private final BigDecimal threshold;

    public LargeOperationAlert(BigDecimal threshold) {
        this.threshold = threshold;
    }

    @Override
    public void onTransaction(Transaction t) {
        if (t.getAmount().abs().compareTo(threshold) >= 0) {
            System.out.println("  [МОНИТОРИНГ] Крупная операция " + t.getType().getLabel()
                    + " по счёту " + t.getAccountId() + ": " + t.getAmount().toPlainString());
        }
    }
}
