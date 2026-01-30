package ru.kata.spring.boot_security.demo.dao;

import org.springframework.stereotype.Repository;
import ru.kata.spring.boot_security.demo.model.User;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import java.util.List;
import java.util.Optional;

@Repository
class UserDaoImpl implements UserDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<User> getAllUsers() {
        return entityManager.createQuery("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles", User.class)
                .getResultList();
    }

    @Override
    public Optional<User> getUserById(long id) {
        User user = entityManager.find(User.class, id);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try {
            String query = "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username";
            User user = entityManager.createQuery(query, User.class)
                    .setParameter("username", username)
                    .getSingleResult();
            return Optional.of(user);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public User save(User user) {
        entityManager.persist(user);
        return user;
    }

    @Override
    public void update(User user) {
        // ОДИН ЗАПРОС для обновления всех полей пользователя
        StringBuilder jpql = new StringBuilder(
                "UPDATE User u SET u.name = :name, u.lastName = :lastName, " +
                        "u.age = :age, u.username = :username"
        );

        // Добавляем пароль, только если он указан
        boolean updatePassword = user.getPassword() != null && !user.getPassword().trim().isEmpty();
        if (updatePassword) {
            jpql.append(", u.password = :password");
        }

        jpql.append(" WHERE u.id = :id");

        Query query = entityManager.createQuery(jpql.toString())
                .setParameter("name", user.getName())
                .setParameter("lastName", user.getLastName())
                .setParameter("age", user.getAge())
                .setParameter("username", user.getUsername())
                .setParameter("id", user.getId());

        if (updatePassword) {
            query.setParameter("password", user.getPassword());
        }

        query.executeUpdate();

        // Для ManyToMany связи нужно отдельно обновить роли
        updateUserRoles(user);
    }

    @Override
    public void delete(long id) {
        User user = entityManager.find(User.class, id);
        if (user != null) {
            entityManager.remove(user);
        }
    }

    /**
     * Обновляет роли пользователя одним запросом
     */
    private void updateUserRoles(User user) {
        // 1. Удаляем все текущие связи пользователя с ролями
        Query deleteQuery = entityManager.createNativeQuery(
                        "DELETE FROM users_roles WHERE user_id = :userId")
                .setParameter("userId", user.getId());
        deleteQuery.executeUpdate();

        // 2. Добавляем новые связи, если есть роли
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            User managedUser = entityManager.find(User.class, user.getId());
            if (managedUser != null) {
                // Обновляем роли у управляемой сущности
                managedUser.setRoles(user.getRoles());
                entityManager.merge(managedUser);
            }
        }
    }
}