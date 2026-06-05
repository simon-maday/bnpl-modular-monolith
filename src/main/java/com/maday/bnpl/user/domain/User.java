package com.maday.bnpl.user.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

// domain/User.java
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String name;

    private LocalDateTime createdAt;

    protected User() {
    }

    private User(Builder builder) {
        this.username = builder.username;
        this.name = builder.name;
        this.createdAt = builder.createdAt;
    }


    // Factory method (DDD style)
    public static User create(String username, String name) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        return User.builder()
                .username(username)
                .name(name)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // Behavior (not just data)
    public void changeName(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = newName;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Builder Pattern

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String username;
        private String name;
        private LocalDateTime createdAt;

        public Builder username(String username) {
            Objects.requireNonNull(username, "Username cannot be empty");
            this.username = username;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public User build() {
            Objects.requireNonNull(username, "Username cannot be empty");
            return new User(this);
        }
    }
}