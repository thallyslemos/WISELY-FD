package com.wisely.library.controller;

import com.wisely.library.dto.LibrarySettingsRequestDTO;
import com.wisely.library.dto.LibrarySettingsResponseDTO;
import com.wisely.library.service.LibrarySettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Configurações", description = "Gerenciamento de configurações da biblioteca")
public class SettingsController {

    private final LibrarySettingsService settingsService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Obter configurações", description = "Retorna configurações atuais da biblioteca")
    public ResponseEntity<LibrarySettingsResponseDTO> getSettings() {
        return ResponseEntity.ok(settingsService.getCurrentSettings());
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualizar configurações", description = "Atualiza configurações da biblioteca")
    public ResponseEntity<LibrarySettingsResponseDTO> updateSettings(
            @Valid @RequestBody LibrarySettingsRequestDTO request) {
        return ResponseEntity.ok(settingsService.updateSettings(request));
    }
}
