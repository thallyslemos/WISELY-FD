package com.wisely.library.service.impl;

import com.wisely.library.dto.LibrarySettingsRequestDTO;
import com.wisely.library.dto.LibrarySettingsResponseDTO;
import com.wisely.library.entity.LibrarySettings;
import com.wisely.library.exception.ResourceNotFoundException;
import com.wisely.library.repository.LibrarySettingsRepository;
import com.wisely.library.service.LibrarySettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LibrarySettingsServiceImpl implements LibrarySettingsService {

    private final LibrarySettingsRepository settingsRepository;

    @Override
    @Transactional(readOnly = true)
    public LibrarySettingsResponseDTO getCurrentSettings() {
        LibrarySettings settings = settingsRepository.findCurrentSettings()
                .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));
        return toResponseDTO(settings);
    }

    @Override
    @Transactional
    public LibrarySettingsResponseDTO updateSettings(LibrarySettingsRequestDTO request) {
        LibrarySettings settings = settingsRepository.findCurrentSettings()
                .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));
        
        settings.setDiasEmprestimo(request.getDiasEmprestimo());
        settings.setTaxaMultaDiaria(request.getTaxaMultaDiaria());
        settings.setMaxEmprestimosPorAluno(request.getMaxEmprestimosPorAluno());
        settings.setMaxRenovacoes(request.getMaxRenovacoes());
        settings.setMaxReservasPorLivro(request.getMaxReservasPorLivro());
        settings.setDiasParaReserva(request.getDiasParaReserva());
        settings.setHorarioFuncionamento(request.getHorarioFuncionamento());
        settings.setEmailNotificacoes(request.getEmailNotificacoes());
        settings.setUpdatedAt(LocalDateTime.now());
        
        LibrarySettings saved = settingsRepository.save(settings);
        return toResponseDTO(saved);
    }

    private LibrarySettingsResponseDTO toResponseDTO(LibrarySettings settings) {
        LibrarySettingsResponseDTO dto = new LibrarySettingsResponseDTO();
        dto.setId(settings.getId());
        dto.setDiasEmprestimo(settings.getDiasEmprestimo());
        dto.setTaxaMultaDiaria(settings.getTaxaMultaDiaria());
        dto.setMaxEmprestimosPorAluno(settings.getMaxEmprestimosPorAluno());
        dto.setMaxRenovacoes(settings.getMaxRenovacoes());
        dto.setMaxReservasPorLivro(settings.getMaxReservasPorLivro());
        dto.setDiasParaReserva(settings.getDiasParaReserva());
        dto.setHorarioFuncionamento(settings.getHorarioFuncionamento());
        dto.setEmailNotificacoes(settings.getEmailNotificacoes());
        dto.setUpdatedAt(settings.getUpdatedAt());
        return dto;
    }
}
