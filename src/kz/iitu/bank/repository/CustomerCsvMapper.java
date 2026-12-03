package kz.iitu.bank.repository;

import kz.iitu.bank.model.Customer;

public class CustomerCsvMapper implements CsvMapper<Customer> {

    @Override
    public String header() {
        return "id;fullName;phone";
    }

    @Override
    public String toCsv(Customer c) {
        return String.join(SEPARATOR, c.getId(), c.getFullName(), c.getPhone());
    }

    @Override
    public Customer fromCsv(String line) {
        String[] p = CsvMapper.split(line, 3);
        return new Customer(p[0].trim(), p[1].trim(), p[2].trim());
    }
}

