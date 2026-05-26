package com.blog.user;

import com.blog.user.dto.LoginRequest;
import com.blog.user.dto.LoginResponse;
import com.blog.user.dto.RegisterRequest;
import com.blog.user.dto.UserDTO;

// MIGRATION NOTE: On migration, replace UserServiceImpl with a Feign client
// that calls user-service REST endpoints. Interface contract stays identical.
//
// getUserEntityById() is an internal convenience method that leaks the JPA entity
// across module boundaries — REMOVE this from the interface after migration and
// replace all callers with getUserById() (returns UserDTO, not entity).
public interface UserService {
    UserDTO register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    UserDTO getUserById(Long id);
    UserDTO getUserByUsername(String username);
    UserDTO updateProfile(Long userId, String bio);

    // Internal use only — remove after migration to microservices
    User getUserEntityById(Long id);
}
