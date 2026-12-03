package kz.iitu.bank.model;

public enum TransactionType {
    DEPOSIT("Пополнение"),
    WITHDRAWAL("Снятие"),
    TRANSFER_IN("Перевод (входящий)"),
    TRANSFER_OUT("Перевод (исходящий)"),
    INTEREST("Проценты"),
    FEE("Комиссия");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
