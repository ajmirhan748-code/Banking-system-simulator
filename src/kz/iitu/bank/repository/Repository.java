package kz.iitu.bank.repository;

import kz.iitu.bank.model.Identifiable;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;


public interface Repository<T extends Identifiable> {

    void save(T item);

    Optional<T> findById(String id);

    List<T> findAll();

    boolean delete(String id);

    int count();

    default List<T> findBy(Predicate<? super T> condition) {
        return findAll().stream()
                .filter(condition)
                .toList();
    }

    default boolean exists(String id) {
        return findById(id).isPresent();
    }
}
