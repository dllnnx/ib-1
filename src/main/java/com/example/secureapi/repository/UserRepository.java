package com.example.secureapi.repository;

import com.example.secureapi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA сам генерирует параметризованные SQL-запросы
 * из имени метода — ручная конкатенация строк отсутствует,
 * поэтому SQL-инъекции невозможны.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}
