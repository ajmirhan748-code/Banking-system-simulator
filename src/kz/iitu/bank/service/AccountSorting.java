package kz.iitu.bank.service;

import kz.iitu.bank.model.Account;

import java.util.Comparator;

public final class AccountSorting {

    public static final Comparator<Account> BY_NUMBER = Comparator.naturalOrder();

    public static final Comparator<Account> BY_BALANCE_DESC =
            Comparator.comparing(Account::getBalance).reversed();

    public static final Comparator<Account> BY_OWNER_THEN_NUMBER =
            Comparator.comparing(Account::getOwnerId).thenComparing(Comparator.naturalOrder());

    public static final Comparator<Account> BY_TYPE_THEN_BALANCE =
            Comparator.comparing(Account::getType)
                    .thenComparing(Account::getBalance, Comparator.reverseOrder());

    private AccountSorting() {
    }
}