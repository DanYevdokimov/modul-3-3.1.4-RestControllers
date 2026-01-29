package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dao.UserDAO;
import ru.kata.spring.boot_security.demo.model.User;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserDAO userDAO;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserDAO userDAO, RoleService roleService, PasswordEncoder passwordEncoder) {
        this.userDAO = userDAO;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(long id) {
        return userDAO.getUserById(id)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + id + " not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }
        String username = auth.getName();
        return userDAO.findByUsername(username);
    }

    @Override
    @Transactional
    public User saveUser(User user, List<Long> roleIds) {
        // Бизнес-логика: проверка уникальности username
        Optional<User> existingUser = userDAO.findByUsername(user.getUsername());
        if (existingUser.isPresent()) {
            throw new RuntimeException("User with username " + user.getUsername() + " already exists");
        }

        // Бизнес-логика: шифрование пароля
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Бизнес-логика: назначение ролей
        if (roleIds != null && !roleIds.isEmpty()) {
            user.setRoles(roleService.getRolesByIds(roleIds));
        }

        return userDAO.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(long id) {
        // Бизнес-логика: проверка существования пользователя
        if (!userDAO.getUserById(id).isPresent()) {
            throw new EntityNotFoundException("User with id " + id + " not found");
        }
        userDAO.delete(id);
    }

    @Override
    @Transactional
    public void updateUser(User user, List<Long> roleIds) {
        // Бизнес-логика: получаем существующего пользователя
        User existingUser = getUserById(user.getId());

        // Бизнес-логика: проверка уникальности username
        if (!existingUser.getUsername().equals(user.getUsername())) {
            Optional<User> userWithSameUsername = userDAO.findByUsername(user.getUsername());
            if (userWithSameUsername.isPresent() && userWithSameUsername.get().getId() != user.getId()) {
                throw new RuntimeException("User with username " + user.getUsername() + " already exists");
            }
        }

        // Бизнес-логика: обновление пароля если указан
        boolean updatePassword = user.getPassword() != null && !user.getPassword().trim().isEmpty();
        if (updatePassword) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        // Бизнес-логика: обновление базовой информации
        existingUser.setName(user.getName());
        existingUser.setLastName(user.getLastName());
        existingUser.setAge(user.getAge());
        existingUser.setUsername(user.getUsername());

        // Бизнес-логика: обновление ролей
        if (roleIds != null) {
            existingUser.setRoles(roleService.getRolesByIds(roleIds));
        }

        userDAO.update(existingUser);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userDAO.findByUsername(username)
                .orElse(null);
    }
}