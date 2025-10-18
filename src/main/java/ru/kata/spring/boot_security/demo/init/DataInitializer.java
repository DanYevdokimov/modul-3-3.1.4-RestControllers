package ru.kata.spring.boot_security.demo.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserService userService;
    private final RoleService roleService;

    @PersistenceContext
    private EntityManager entityManager;

    public DataInitializer(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        DataInitializer that = (DataInitializer) o;
        return Objects.equals(userService, that.userService) && Objects.equals(roleService, that.roleService) && Objects.equals(entityManager, that.entityManager);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userService, roleService, entityManager);
    }

    @Override
    public void run(String... args) {
        // Создаем или получаем роли
        Role adminRole = roleService.getRoleByName("ROLE_ADMIN"); // Убрано .orElse(null)
        if (adminRole == null) {
            adminRole = new Role("ROLE_ADMIN");
            roleService.saveRole(adminRole);
        }

        Role userRole = roleService.getRoleByName("ROLE_USER"); // Убрано .orElse(null)
        if (userRole == null) {
            userRole = new Role("ROLE_USER");
            roleService.saveRole(userRole);
        }

        // Проверяем существование админа через UserService
        User adminUser = userService.findByUsername("admin@mail.ru");
        if (adminUser == null) {
            adminUser = new User();
            adminUser.setUsername("admin@mail.ru");
            adminUser.setPassword("admin"); // Пароль будет закодирован в UserService
            adminUser.setName("Alex");
            adminUser.setLastName("Smith");
            adminUser.setAge((byte) 12);
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            adminRoles.add(userRole);
            adminUser.setRoles(adminRoles);

            // Собираем ID ролей для передачи в saveUser
            List<Long> adminRoleIds = new ArrayList<>();
            adminRoleIds.add(adminRole.getId());
            adminRoleIds.add(userRole.getId());
            userService.saveUser(adminUser, adminRoleIds);
            System.out.println("Admin user created successfully!");
        }

        // Проверяем существование обычного пользователя через UserService
        User regularUser = userService.findByUsername("user@mail.ru");
        if (regularUser == null) {
            regularUser = new User();
            regularUser.setUsername("user@mail.ru");
            regularUser.setPassword("user"); // Исправлено: пароль должен быть "user"
            regularUser.setName("Adam");
            regularUser.setLastName("Black");
            regularUser.setAge((byte) 60);
            Set<Role> userRoles = new HashSet<>();
            userRoles.add(userRole);
            regularUser.setRoles(userRoles);

            userService.saveUser(regularUser, List.of(userRole.getId()));
            System.out.println("Regular user created successfully!");
        }
    }
}