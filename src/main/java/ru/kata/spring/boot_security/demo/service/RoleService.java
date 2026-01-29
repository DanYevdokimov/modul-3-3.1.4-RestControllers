package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.model.Role;

import java.util.List;
import java.util.Set;

public interface RoleService {
    List<Role> getAllRoles();
    Role getRoleByName(String roleName);
    Role getRoleById(long roleId);
    void saveRole(Role role);

    // Добавлен новый метод
    Set<Role> getRolesByIds(List<Long> roleIds);
}