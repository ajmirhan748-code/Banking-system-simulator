package kz.iitu.bank.service;

import kz.iitu.bank.model.Transaction;
import kz.iitu.bank.repository.FileStorage;

import java.io.IOException;

public class AuditLogListener implements TransactionListener {

    public static final String FILE_NAME = "audit.log";

    private final FileStorage storage;

    public AuditLogListener(FileStorage storage) {
        this.storage = storage;
    }

    @Override
    public void onTransaction(Transaction t) {
        String line = t.getTimestamp() + " " + t.getId() + " " + t.getType()
                + " счёт=" + t.getAccountId() + " сумма=" + t.getAmount().toPlainString();
        try {
            storage.append(FILE_NAME, line);
        } catch (IOException e) {
           
            System.out.println("  [!] Не удалось записать журнал аудита: " + e.getMessage());
        }
    }
}
