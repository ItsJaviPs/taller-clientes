package cesur.dam.g1.repositories;

import java.util.Optional;

public interface Repository<T, ID> {

    Optional<T> findById(ID id);

    T save(T entity);
}