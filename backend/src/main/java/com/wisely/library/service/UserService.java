package com.wisely.library.service;

import com.wisely.library.dto.UserRequestDTO;
import com.wisely.library.dto.UserResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {
    UserResponseDTO createUser(UserRequestDTO request);
    UserResponseDTO getUserById(UUID id);
    Page<UserResponseDTO> getAllUsers(String search, Boolean active, Pageable pageable);
    UserResponseDTO updateUser(UUID id, UserRequestDTO request);
    void deleteUser(UUID id);
    UserResponseDTO activateUser(UUID id);
    UserResponseDTO deactivateUser(UUID id);
}
