package kz.iitu.bank.model;

public enum AccountType {
    CHECKING("Текущий"),
    SAVINGS("Сберегательный"),
    CREDIT("Кредитный");

    private final String label;

    AccountType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
