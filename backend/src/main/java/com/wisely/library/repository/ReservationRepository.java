package com.wisely.library.repository;

import com.wisely.library.entity.Reservation;
import com.wisely.library.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    Page<Reservation> findByStudentMatricula(String matricula, Pageable pageable);

    List<Reservation> findByBookIsbn(String isbn);

    List<Reservation> findByBookIsbnAndStatusOrderByPosicaoFilaAsc(String isbn, ReservationStatus status);

    Optional<Reservation> findFirstByBookIsbnAndStatusOrderByPosicaoFilaAsc(String isbn, ReservationStatus status);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.book.isbn = :isbn AND r.status = 'ATIVA'")
    long countActiveByBook(@Param("isbn") String isbn);

    boolean existsByStudentMatriculaAndBookIsbnAndStatus(String matricula, String isbn, ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.status = 'ATIVA' AND r.dataExpiracao < CURRENT_DATE")
    List<Reservation> findExpiredReservations();

    @Modifying
    @Query("UPDATE Reservation r SET r.posicaoFila = r.posicaoFila - 1 " +
           "WHERE r.book.isbn = :isbn AND r.status = 'ATIVA' AND r.posicaoFila > :posicao")
    void updateQueuePositions(@Param("isbn") String isbn, @Param("posicao") int posicao);

    @Modifying
    @Query("UPDATE Reservation r SET r.status = 'ATENDIDA' WHERE r.id = :id")
    void markAsAttended(@Param("id") UUID id);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status = 'ATIVA'")
    long countActiveReservations();
}
