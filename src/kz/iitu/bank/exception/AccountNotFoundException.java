package kz.iitu.bank.exception;

public class AccountNotFoundException extends BankException {

    private static final long serialVersionUID = 1L;

    public AccountNotFoundException(String id) {
        super("Не найдено: " + id);
    }
}
