package kz.iitu.bank.repository;

import kz.iitu.bank.model.Transaction;
import kz.iitu.bank.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionCsvMapper implements CsvMapper<Transaction> {

    @Override
    public String header() {
        return "id;type;accountId;counterpartyId;amount;balanceAfter;timestamp";
    }

    @Override
    public String toCsv(Transaction t) {
        return String.join(SEPARATOR,
                t.getId(), t.getType().name(), t.getAccountId(), t.getCounterpartyId(),
                t.getAmount().toPlainString(), t.getBalanceAfter().toPlainString(),
                t.getTimestamp().toString());
    }

    @Override
    public Transaction fromCsv(String line) {
        String[] p = CsvMapper.split(line, 7);
        return new Transaction(p[0].trim(), TransactionType.valueOf(p[1].trim()), p[2].trim(), p[3].trim(),
                new BigDecimal(p[4].trim()), new BigDecimal(p[5].trim()), LocalDateTime.parse(p[6].trim()));
    }
}
