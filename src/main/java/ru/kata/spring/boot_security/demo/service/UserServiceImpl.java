package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;

import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import javax.persistence.PersistenceContext;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    @PersistenceContext
    private EntityManager entityManager;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    // Убрана аннотация @Autowired - Spring автоматически инжектирует зависимости
    public UserServiceImpl(RoleService roleService, PasswordEncoder passwordEncoder) {
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return entityManager.createQuery("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles", User.class)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(long id) {
        User user = entityManager.find(User.class, id);
        if (user == null) {
            throw new EntityNotFoundException("User with id " + id + " not found");
        }
        // Инициализируем роли, если они lazy
        user.getRoles().size();
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }
        String username = auth.getName();
        return Optional.ofNullable(findByUsername(username));
    }

    @Override
    @Transactional
    public User saveUser(User user, List<Long> roleIds) {
        // Проверяем уникальность username
        User existingUser = findByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("User with username " + user.getUsername() + " already exists");
        }

        // Кодируем пароль
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Устанавливаем роли
        if (roleIds != null && !roleIds.isEmpty()) {
            Set<Role> roles = new HashSet<>();
            for (Long roleId : roleIds) {
                Role role = roleService.getRoleById(roleId);
                if (role != null) {
                    roles.add(role);
                }
            }
            user.setRoles(roles);
        }

        // Сохраняем пользователя
        entityManager.persist(user);
        return user;
    }

    @Override
    @Transactional
    public void deleteUser(long id) {
        User user = getUserById(id);
        entityManager.remove(user);
    }

    @Override
    @Transactional
    public void updateUser(User user, List<Long> roleIds) {
        User existingUser = getUserById(user.getId());

        // Проверяем уникальность нового username
        if (!existingUser.getUsername().equals(user.getUsername())) {
            User userWithSameUsername = findByUsername(user.getUsername());
            if (userWithSameUsername != null && userWithSameUsername.getId() != user.getId()) {
                throw new RuntimeException("User with username " + user.getUsername() + " already exists");
            }
            existingUser.setUsername(user.getUsername());
        }

        // Обновляем базовые поля
        existingUser.setName(user.getName());
        existingUser.setLastName(user.getLastName());
        existingUser.setAge(user.getAge());

        // Обновляем пароль, если он предоставлен
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        // Обновляем роли
        if (roleIds != null) {
            Set<Role> roles = new HashSet<>();
            for (Long roleId : roleIds) {
                Role role = roleService.getRoleById(roleId);
                if (role != null) {
                    roles.add(role);
                }
            }
            existingUser.setRoles(roles);
        }

        entityManager.merge(existingUser);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        try {
            String query = "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username";
            return entityManager.createQuery(query, User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (javax.persistence.NoResultException e) {
            return null;
        }
    }

    // Дополнительный метод для поиска с Optional (если понадобится)
    @Transactional(readOnly = true)
    public Optional<User> findByUsernameOptional(String username) {
        try {
            String query = "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username";
            User user = entityManager.createQuery(query, User.class)
                    .setParameter("username", username)
                    .getSingleResult();
            return Optional.of(user);
        } catch (javax.persistence.NoResultException e) {
            return Optional.empty();
        }
    }
}