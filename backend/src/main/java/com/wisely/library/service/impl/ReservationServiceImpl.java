package com.wisely.library.service.impl;

import com.wisely.library.dto.ReservationRequestDTO;
import com.wisely.library.dto.ReservationResponseDTO;
import com.wisely.library.entity.Book;
import com.wisely.library.entity.LibrarySettings;
import com.wisely.library.entity.Reservation;
import com.wisely.library.entity.Student;
import com.wisely.library.enums.ReservationStatus;
import com.wisely.library.exception.BusinessException;
import com.wisely.library.exception.ResourceNotFoundException;
import com.wisely.library.repository.BookRepository;
import com.wisely.library.repository.LibrarySettingsRepository;
import com.wisely.library.repository.ReservationRepository;
import com.wisely.library.repository.StudentRepository;
import com.wisely.library.service.ReservationService;
import com.wisely.library.util.SortValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final LibrarySettingsRepository settingsRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationResponseDTO> getAllReservations(Pageable pageable) {
        SortValidator.validateReservationSort(pageable);
        return reservationRepository.findAll(pageable)
                .map(this::toResponseDTO);
    }

    @Override
    @Transactional
    public ReservationResponseDTO createReservation(ReservationRequestDTO request) {
        log.info("Criando reserva para aluno: {}, livro: {}", 
                request.getAlunoMatricula(), request.getLivroIsbn());

        // Validar aluno
        Student student = studentRepository.findById(request.getAlunoMatricula())
                .orElseThrow(() -> new ResourceNotFoundException("Aluno", "matrícula", request.getAlunoMatricula()));

        // Validar livro
        Book book = bookRepository.findById(request.getLivroIsbn())
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "ISBN", request.getLivroIsbn()));

        // Verificar se já tem reserva ativa
        if (reservationRepository.existsByStudentMatriculaAndBookIsbnAndStatus(
                student.getMatricula(), book.getIsbn(), ReservationStatus.ATIVA)) {
            throw new BusinessException("Aluno já possui reserva ativa para este livro");
        }

        // Verificar limite de reservas por livro
        LibrarySettings settings = settingsRepository.findCurrentSettings()
                .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));

        long reservasAtivas = reservationRepository.countActiveByBook(book.getIsbn());
        if (reservasAtivas >= settings.getMaxReservasPorLivro()) {
            throw new BusinessException("Fila de reservas cheia para este livro");
        }

        // Calcular posição na fila
        int posicao = (int) reservasAtivas + 1;

        // Calcular data de expiração
        LocalDate dataExpiracao = LocalDate.now().plusDays(settings.getDiasParaReserva());

        Reservation reservation = Reservation.builder()
                .student(student)
                .book(book)
                .posicaoFila(posicao)
                .status(ReservationStatus.ATIVA)
                .dataReserva(LocalDateTime.now())
                .dataExpiracao(dataExpiracao)
                .build();

        reservation = reservationRepository.save(reservation);

        log.info("Reserva criada na posição {} da fila", posicao);

        return toResponseDTO(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO getReservationById(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
        return toResponseDTO(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationResponseDTO> getReservationsByStudent(String matricula, Pageable pageable) {
        return reservationRepository.findByStudentMatricula(matricula, pageable)
                .map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> getQueueByBook(String isbn) {
        return reservationRepository
                .findByBookIsbnAndStatusOrderByPosicaoFilaAsc(isbn, ReservationStatus.ATIVA)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelReservation(UUID reservationId) {
        log.info("Cancelando reserva: {}", reservationId);

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", reservationId));

        if (reservation.getStatus() != ReservationStatus.ATIVA) {
            throw new BusinessException("Reserva não está ativa");
        }

        int posicaoRemovida = reservation.getPosicaoFila();
        String isbn = reservation.getBook().getIsbn();

        reservation.setStatus(ReservationStatus.CANCELADA);
        reservationRepository.save(reservation);

        // Reorganizar fila
        reservationRepository.updateQueuePositions(isbn, posicaoRemovida);

        log.info("Reserva cancelada e fila reorganizada");
    }

    private ReservationResponseDTO toResponseDTO(Reservation reservation) {
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setId(reservation.getId());
        dto.setAlunoMatricula(reservation.getStudent().getMatricula());
        dto.setAlunoNome(reservation.getStudent().getNome());
        dto.setLivroIsbn(reservation.getBook().getIsbn());
        dto.setLivroTitulo(reservation.getBook().getTitulo());
        dto.setPosicaoFila(reservation.getPosicaoFila());
        dto.setStatus(reservation.getStatus().name());
        dto.setDataReserva(reservation.getDataReserva());
        dto.setDataExpiracao(reservation.getDataExpiracao());
        dto.setNotificadoEm(reservation.getNotificadoEm());
        return dto;
    }
}
