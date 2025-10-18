package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.model.Role;

import java.util.List;

public interface RoleService {
    List<Role> getAllRoles();
    Role getRoleByName(String roleName);
    Role getRoleById(long roleId);

    // Проверьте, какая сигнатура здесь:
    // Вариант A: void saveRole(Role role)
    // Вариант B: Role saveRole(Role role)
    void saveRole(Role role); // ИЛИ Role saveRole(Role role);
}