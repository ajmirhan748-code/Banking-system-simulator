package kz.iitu.bank.service;

import kz.iitu.bank.model.Transaction;

@FunctionalInterface
public interface TransactionListener {

    void onTransaction(Transaction transaction);
}
