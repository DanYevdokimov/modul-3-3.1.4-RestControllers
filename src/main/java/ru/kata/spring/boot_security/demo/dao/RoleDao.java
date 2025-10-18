package ru.kata.spring.boot_security.demo.dao;

import ru.kata.spring.boot_security.demo.model.Role;

import java.util.List;

public interface RoleDao {


    List<Role> getAllRoles();


    Role getRoleByName(String roleName);


    Role getRoleById(long id);


    Role saveRole(Role role);
}