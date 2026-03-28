package com.wisely.library.service;

import com.wisely.library.dto.AuthResponseDTO;
import com.wisely.library.dto.LoginRequestDTO;

public interface AuthService {
    AuthResponseDTO login(LoginRequestDTO request);
    AuthResponseDTO refreshToken(String refreshToken);
    void logout(String token);
}
