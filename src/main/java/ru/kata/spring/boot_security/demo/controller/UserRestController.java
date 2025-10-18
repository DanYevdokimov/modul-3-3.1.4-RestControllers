package ru.kata.spring.boot_security.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.Optional;

@RestController
@RequestMapping("/api")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users/current")
    public ResponseEntity<User> getCurrentUser() {
        Optional<User> userOptional = userService.getCurrentUser();
        return userOptional.map(user -> new ResponseEntity<>(user, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.UNAUTHORIZED));
    }

    // Пример метода с @RequestParam, если бы он понадобился
    @GetMapping("/users/byId")
    public ResponseEntity<User> getUserById(@RequestParam Long id) {
        // URL: /api/users/byId?id=123
        try {
            User user = userService.getUserById(id);
            return new ResponseEntity<>(user, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Пример с несколькими @RequestParam параметрами
    @GetMapping("/users/search")
    public ResponseEntity<User> searchUser(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email) {
        // URL: /api/users/search?username=john&email=john@example.com
        // Логика поиска пользователя
        return new ResponseEntity<>(HttpStatus.OK);
    }
}