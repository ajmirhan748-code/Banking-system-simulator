package kz.iitu.bank.app;

import kz.iitu.bank.exception.BankException;
import kz.iitu.bank.model.AccountFactory;
import kz.iitu.bank.model.AccountType;
import kz.iitu.bank.model.Customer;
import kz.iitu.bank.service.BankService;

import java.math.BigDecimal;

final class DemoData {

    private DemoData() {
    }

    static void fill(BankService bank) throws BankException {
        Customer aigerim = bank.registerCustomer("Айгерим Сатпаева", "+77011234567");
        Customer daniyar = bank.registerCustomer("Данияр Ахметов", "+77027654321");
        Customer olga = bank.registerCustomer("Ольга Ким", "+77770001122");

        String a1 = bank.openAccount(aigerim.getId(), AccountType.CHECKING, new BigDecimal("120000"),
                AccountFactory.defaultParams(AccountType.CHECKING)).getId();
        String a2 = bank.openAccount(aigerim.getId(), AccountType.SAVINGS, new BigDecimal("500000"),
                AccountFactory.defaultParams(AccountType.SAVINGS)).getId();
        String d1 = bank.openAccount(daniyar.getId(), AccountType.CHECKING, new BigDecimal("15000"),
                AccountFactory.defaultParams(AccountType.CHECKING)).getId();
        String d2 = bank.openAccount(daniyar.getId(), AccountType.CREDIT, BigDecimal.ZERO,
                AccountFactory.defaultParams(AccountType.CREDIT)).getId();
        String o1 = bank.openAccount(olga.getId(), AccountType.SAVINGS, new BigDecimal("2000000"),
                AccountFactory.defaultParams(AccountType.SAVINGS)).getId();

        bank.transfer(a1, d1, new BigDecimal("25000"));
        bank.withdraw(d2, new BigDecimal("80000"));   // Данияр взял деньги в кредит
        bank.transfer(o1, a2, new BigDecimal("100000"));
    }
}
