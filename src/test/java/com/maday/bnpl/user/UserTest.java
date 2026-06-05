package com.maday.bnpl.user;

import com.maday.bnpl.user.domain.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserTest {

    @Test
    void shouldCreateUserSuccessfully() {
        var user = User.create("john_doe", "John");

        assertEquals("john_doe", user.getUsername());
        assertEquals("John", user.getName());
    }

    @Test
    void shouldFailWhenUsernameIsBlank() {
        assertThrows(IllegalArgumentException.class, () ->
                User.create("", "John")
        );
    }

    @Test
    void shouldChangeName() {
        User user = User.create("john", "John");

        user.changeName("Johnny");

        assertEquals("Johnny", user.getName());
    }
}