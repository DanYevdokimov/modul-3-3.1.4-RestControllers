package ru.kata.spring.boot_security.demo.dao;

import ru.kata.spring.boot_security.demo.model.User;
import java.util.List;
import java.util.Optional;

public interface UserDAO {
    List<User> getAllUsers();
    Optional<User> getUserById(long id);
    Optional<User> findByUsername(String username);
    User save(User user);
    void update(User user);
    void delete(long id);
}