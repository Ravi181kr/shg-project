
package com.shg.shg_api.service;

import java.util.List;

import com.shg.shg_api.dto.CreateUserRequest;
import com.shg.shg_api.dto.UserResponse;
import com.shg.shg_api.entity.AppUser;
import com.shg.shg_api.repository.AppUserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserManagementService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserManagementService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        String username = request.username().trim();

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists");
        }

        AppUser user = new AppUser();

        user.setUsername(username);
        user.setPasswordHash(
                passwordEncoder.encode(request.password()));
        user.setRole("USER");
        user.setEnabled(true);

        AppUser savedUser = userRepository.save(user);

        return toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, boolean enabled) {

        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if ("ADMIN".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Administrator accounts cannot be disabled using this API");
        }

        user.setEnabled(enabled);

        AppUser savedUser = userRepository.save(user);

        return toResponse(savedUser);
    }

    private UserResponse toResponse(AppUser user) {

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.isEnabled()
        );
    }
}
