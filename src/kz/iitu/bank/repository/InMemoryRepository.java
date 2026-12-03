package kz.iitu.bank.repository;

import kz.iitu.bank.model.Identifiable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryRepository<T extends Identifiable> implements Repository<T> {

    private final Map<String, T> items = new LinkedHashMap<>();

    @Override
    public void save(T item) {
        Objects.requireNonNull(item, "Нельзя сохранить null");
        items.put(item.getId(), item);
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public boolean delete(String id) {
        return items.remove(id) != null;
    }

    @Override
    public int count() {
        return items.size();
    }
}

