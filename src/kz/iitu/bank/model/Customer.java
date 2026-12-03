package kz.iitu.bank.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;


public class Customer implements Identifiable {

    private static final Pattern PHONE = Pattern.compile("\\+7\\d{10}");

    private final String id;
    private String fullName;
    private String phone;

    private final Set<String> accountIds = new LinkedHashSet<>();

    public Customer(String id, String fullName, String phone) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id клиента не может быть пустым");
        }
        this.id = id;
        setFullName(fullName);
        setPhone(phone);
    }

    public final void setFullName(String fullName) {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new IllegalArgumentException("ФИО должно содержать минимум 2 символа");
        }
        if (fullName.contains(";")) {
            throw new IllegalArgumentException("ФИО не может содержать символ ';'");
        }
        this.fullName = fullName.trim();
    }

    public final void setPhone(String phone) {
        if (phone == null || !PHONE.matcher(phone).matches()) {
            throw new IllegalArgumentException("Телефон в формате +7XXXXXXXXXX");
        }
        this.phone = phone;
    }

    public void addAccount(String accountId) {
        accountIds.add(accountId);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public Set<String> getAccountIds() {
        return Collections.unmodifiableSet(accountIds);
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-25s | %s | счетов: %d", id, fullName, phone, accountIds.size());
    }
}
