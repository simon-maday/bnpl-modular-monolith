package com.maday.bnpl.user.application;

import com.maday.bnpl.user.domain.User;
import com.maday.bnpl.user.infrastructure.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User createUser(String username, String name) {
        return repository.save(User.builder().username(username).name(name).build());
    }

    public User getUser(String username) {
        return this.repository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
