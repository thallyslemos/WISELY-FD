package com.wisely.library.service;

import com.wisely.library.dto.LibrarySettingsRequestDTO;
import com.wisely.library.dto.LibrarySettingsResponseDTO;

public interface LibrarySettingsService {
    LibrarySettingsResponseDTO getCurrentSettings();
    LibrarySettingsResponseDTO updateSettings(LibrarySettingsRequestDTO request);
}
