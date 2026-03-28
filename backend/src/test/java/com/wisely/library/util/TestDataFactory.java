package com.wisely.library.util;

import com.wisely.library.entity.*;
import com.wisely.library.enums.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class TestDataFactory {

    public static User createUser() {
        return createUser("testuser", "test@example.com");
    }

    public static User createUser(String username, String email) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash("$2a$12$testpasswordhash");
        user.setActive(true);
        user.setEmailVerified(true);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    public static Role createRole(UserRole userRole) {
        Role role = new Role();
        role.setId(UUID.randomUUID());
        role.setName(userRole);
        role.setDescription(userRole.name() + " role");
        role.setCreatedAt(LocalDateTime.now());
        return role;
    }

    public static Student createStudent() {
        return createStudent("2024001", "João Teste", StudentStatus.ATIVO);
    }

    public static Student createStudent(String matricula, String nome, StudentStatus status) {
        Student student = new Student();
        student.setMatricula(matricula);
        student.setNome(nome);
        student.setCpf("12345678901");
        student.setEmail(matricula + "@estudante.edu");
        student.setTelefone("11999990000");
        student.setCurso("Engenharia");
        student.setDataNascimento(LocalDate.of(2000, 5, 15));
        student.setStatus(status);
        student.setCreatedAt(LocalDateTime.now());
        return student;
    }

    public static Category createCategory() {
        Category category = new Category();
        category.setId(UUID.randomUUID());
        category.setNome("Tecnologia");
        category.setDescricao("Livros de tecnologia");
        category.setCor("#3B82F6");
        category.setCreatedAt(LocalDateTime.now());
        return category;
    }

    public static Book createBook() {
        return createBook("9788575226329", "Clean Code", "Robert C. Martin");
    }

    public static Book createBook(String isbn, String titulo, String autor) {
        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitulo(titulo);
        book.setAutor(autor);
        book.setEditora("Prentice Hall");
        book.setAnoPublicacao(2008);
        book.setEdicao("1ª");
        book.setGenero("Tecnologia");
        book.setIdioma("Português");
        book.setExemplaresDisponiveis(3);
        book.setTotalExemplares(5);
        book.setCreatedAt(LocalDateTime.now());
        return book;
    }

    public static BookCopy createBookCopy(Book book) {
        BookCopy copy = new BookCopy();
        copy.setId(UUID.randomUUID());
        copy.setBook(book);
        copy.setCodigoBarras("COPY001");
        copy.setStatus(CopyStatus.DISPONIVEL);
        copy.setCondicao(CopyCondition.BOM);
        copy.setCreatedAt(LocalDateTime.now());
        return copy;
    }

    public static LibrarySettings createLibrarySettings() {
        LibrarySettings settings = new LibrarySettings();
        settings.setId(UUID.randomUUID());
        settings.setDiasEmprestimo(14);
        settings.setTaxaMultaDiaria(new BigDecimal("1.00"));
        settings.setMaxEmprestimosPorAluno(5);
        settings.setMaxRenovacoes(2);
        settings.setMaxReservasPorLivro(5);
        settings.setDiasParaReserva(3);
        settings.setUpdatedAt(LocalDateTime.now());
        return settings;
    }

    public static Loan createLoan(Student student, BookCopy copy) {
        Loan loan = new Loan();
        loan.setId(UUID.randomUUID());
        loan.setStudent(student);
        loan.setCopy(copy);
        loan.setBook(copy.getBook());
        loan.setDataEmprestimo(LocalDateTime.now());
        loan.setDataDevolucaoPrevista(LocalDate.now().plusDays(14));
        loan.setStatus(LoanStatus.ATIVO);
        loan.setRenovacoes(0);
        loan.setValorMulta(BigDecimal.ZERO);
        loan.setStatusMulta(FineStatus.PAGO);
        return loan;
    }

    public static Loan createOverdueLoan(Student student, BookCopy copy, int daysOverdue) {
        Loan loan = createLoan(student, copy);
        loan.setDataEmprestimo(LocalDateTime.now().minusDays(14 + daysOverdue));
        loan.setDataDevolucaoPrevista(LocalDate.now().minusDays(daysOverdue));
        return loan;
    }

    public static Reservation createReservation(Student student, Book book) {
        Reservation reservation = new Reservation();
        reservation.setId(UUID.randomUUID());
        reservation.setStudent(student);
        reservation.setBook(book);
        reservation.setPosicaoFila(1);
        reservation.setStatus(ReservationStatus.ATIVA);
        reservation.setDataReserva(LocalDateTime.now());
        reservation.setDataExpiracao(LocalDate.now().plusDays(7));
        return reservation;
    }
}
