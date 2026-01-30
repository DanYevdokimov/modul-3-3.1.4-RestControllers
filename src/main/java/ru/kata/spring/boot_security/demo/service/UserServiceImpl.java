package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dao.UserDao;  // Изменено: UserDAO → UserDao
import ru.kata.spring.boot_security.demo.model.User;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserDao userDao;  // Изменено: userDAO → userDao
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserDao userDao, RoleService roleService, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;  // Изменено: userDAO → userDao
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userDao.getAllUsers();  // Изменено: userDAO → userDao
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(long id) {
        return userDao.getUserById(id)  // Изменено: userDAO → userDao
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
        return userDao.findByUsername(username);  // Изменено: userDAO → userDao
    }

    @Override
    @Transactional
    public User saveUser(User user, List<Long> roleIds) {
        Optional<User> existingUser = userDao.findByUsername(user.getUsername());  // Изменено: userDAO → userDao
        if (existingUser.isPresent()) {
            throw new RuntimeException("User with username " + user.getUsername() + " already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (roleIds != null && !roleIds.isEmpty()) {
            user.setRoles(roleService.getRolesByIds(roleIds));
        }

        return userDao.save(user);  // Изменено: userDAO → userDao
    }

    @Override
    @Transactional
    public void deleteUser(long id) {
        if (!userDao.getUserById(id).isPresent()) {  // Изменено: userDAO → userDao
            throw new EntityNotFoundException("User with id " + id + " not found");
        }
        userDao.delete(id);  // Изменено: userDAO → userDao
    }

    @Override
    @Transactional
    public void updateUser(User user, List<Long> roleIds) {
        // 1. Получаем существующего пользователя из БД
        User existingUser = getUserById(user.getId());

        // 2. Проверка уникальности username
        if (!existingUser.getUsername().equals(user.getUsername())) {
            Optional<User> userWithSameUsername = userDao.findByUsername(user.getUsername());  // Изменено: userDAO → userDao
            if (userWithSameUsername.isPresent() && userWithSameUsername.get().getId() != user.getId()) {
                throw new RuntimeException("User with username " + user.getUsername() + " already exists");
            }
        }

        // 3. Обновление пароля если указан
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // Сохраняем текущий пароль
            user.setPassword(existingUser.getPassword());
        }

        // 4. Обновление ролей
        if (roleIds != null && !roleIds.isEmpty()) {
            user.setRoles(roleService.getRolesByIds(roleIds));
        } else {
            // Сохраняем текущие роли
            user.setRoles(existingUser.getRoles());
        }

        // 5. Копируем ID (важно для merge)
        user.setId(existingUser.getId());

        // 6. ОДИН ВЫЗОВ merge - обновление всех полей одним запросом к БД
        userDao.update(user);  // Изменено: userDAO → userDao
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userDao.findByUsername(username)  // Изменено: userDAO → userDao
                .orElse(null);
    }
}