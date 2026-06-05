package com.maday.bnpl.user.web;

import com.maday.bnpl.user.application.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {

        var user = service.createUser(request.username(), request.name());

        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping("/{username}")
    public ResponseEntity<UserResponse> get(@PathVariable String username) {

        var user = service.getUser(username);

        return ResponseEntity.ok(UserResponse.from(user));
    }
}
