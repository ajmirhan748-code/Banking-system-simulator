package kz.iitu.bank.repository;

import kz.iitu.bank.model.Account;
import kz.iitu.bank.model.AccountFactory;
import kz.iitu.bank.model.AccountType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AccountCsvMapper implements CsvMapper<Account> {

    @Override
    public String header() {
        return "type;id;ownerId;balance;openedOn;param1;param2";
    }

    @Override
    public String toCsv(Account a) {
        List<String> cols = new ArrayList<>(List.of(
                a.getType().name(), a.getId(), a.getOwnerId(),
                a.getBalance().toPlainString(), a.getOpenedOn().toString()));
        a.getParameters().forEach(p -> cols.add(p.toPlainString()));
        while (cols.size() < 7) {
            cols.add("");
        }
        return String.join(SEPARATOR, cols);
    }

    @Override
    public Account fromCsv(String line) {
        String[] p = CsvMapper.split(line, 7);
        AccountType type = AccountType.valueOf(p[0].trim());
        List<BigDecimal> params = new ArrayList<>();
        for (int i = 5; i < 7; i++) {
            if (!p[i].isBlank()) {
                params.add(new BigDecimal(p[i].trim()));
            }
        }
        return AccountFactory.create(type, p[1].trim(), p[2].trim(),
                new BigDecimal(p[3].trim()), LocalDate.parse(p[4].trim()), params);
    }
}

