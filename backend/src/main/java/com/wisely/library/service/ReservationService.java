package com.wisely.library.service;

import com.wisely.library.dto.ReservationRequestDTO;
import com.wisely.library.dto.ReservationResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ReservationService {
    Page<ReservationResponseDTO> getAllReservations(Pageable pageable);
    ReservationResponseDTO createReservation(ReservationRequestDTO request);
    ReservationResponseDTO getReservationById(UUID id);
    Page<ReservationResponseDTO> getReservationsByStudent(String matricula, Pageable pageable);
    List<ReservationResponseDTO> getQueueByBook(String isbn);
    void cancelReservation(UUID reservationId);
}
