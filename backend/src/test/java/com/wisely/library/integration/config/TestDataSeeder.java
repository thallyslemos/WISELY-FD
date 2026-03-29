package com.wisely.library.integration.config;

import com.wisely.library.entity.*;
import com.wisely.library.enums.*;
import com.wisely.library.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Component
public class TestDataSeeder {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private LibrarySettingsRepository settingsRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public void seedAll() {
        seedRolesAndUsers();
        seedLibrarySettings();
        seedStudents();
        seedBooksAndCopies();
        seedLoans();
        seedReservations();
    }

    private void seedRolesAndUsers() {
        // ADMIN Role
        Role adminRole = roleRepository.findByName(UserRole.ADMIN)
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"));
                    r.setName(UserRole.ADMIN);
                    r.setDescription("Administrador");
                    return roleRepository.save(r);
                });

        // LIBRARIAN Role
        Role librarianRole = roleRepository.findByName(UserRole.LIBRARIAN)
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"));
                    r.setName(UserRole.LIBRARIAN);
                    r.setDescription("Bibliotecario");
                    return roleRepository.save(r);
                });

        // Admin User
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440100"));
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@wisely.library");
            admin.setActive(true);
            admin.setEmailVerified(true);
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);
        }

        // Librarian User
        if (userRepository.findByUsername("bibliotecario").isEmpty()) {
            User lib = new User();
            lib.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440101"));
            lib.setUsername("bibliotecario");
            lib.setPasswordHash(passwordEncoder.encode("bib123"));
            lib.setEmail("bib@wisely.library");
            lib.setActive(true);
            lib.setEmailVerified(true);
            lib.setRoles(Set.of(librarianRole));
            userRepository.save(lib);
        }
    }

    private void seedLibrarySettings() {
        if (settingsRepository.findCurrentSettings().isEmpty()) {
            LibrarySettings settings = new LibrarySettings();
            settings.setDiasEmprestimo(14);
            settings.setTaxaMultaDiaria(new BigDecimal("1.00"));
            settings.setMaxEmprestimosPorAluno(3);
            settings.setMaxRenovacoes(2);
            settings.setMaxReservasPorLivro(5);
            settings.setDiasParaReserva(7);
            settingsRepository.save(settings);
        }
    }

    private void seedStudents() {
        String[][] students = {
            {"2024001", "João da Silva", "123.456.789-00", "joao.silva@email.com", "Engenharia de Software"},
            {"2024002", "Maria Santos", "987.654.321-00", "maria.santos@email.com", "Ciência da Computação"},
            {"2024003", "Pedro Oliveira", "111.222.333-44", "pedro.oliveira@email.com", "Sistemas de Informação"},
            {"2024004", "Ana Souza", "555.666.777-88", "ana.souza@email.com", "Design Digital"},
            {"2024005", "Carlos Pereira", "999.888.777-66", "carlos.pereira@email.com", "Administração"},
        };

        for (String[] s : students) {
            if (!studentRepository.existsById(s[0])) {
                Student student = new Student();
                student.setMatricula(s[0]);
                student.setNome(s[1]);
                student.setCpf(s[2]);
                student.setEmail(s[3]);
                student.setCurso(s[4]);
                student.setStatus(StudentStatus.ATIVO);
                student.setDataNascimento(LocalDate.of(2000, 5, 15));
                student.setTelefone("(11) 98765-4321");
                studentRepository.save(student);
            }
        }
    }

    private void seedBooksAndCopies() {
        String[][] books = {
            {"9780134685991", "Effective Java", "Joshua Bloch", "Addison-Wesley", "2018", "Tecnologia", "Inglês", "3"},
            {"9788575225639", "Clean Code", "Robert C. Martin", "Alta Books", "2009", "Tecnologia", "Português", "2"},
            {"9781491950296", "Designing Data-Intensive Applications", "Martin Kleppmann", "O'Reilly", "2017", "Tecnologia", "Inglês", "2"},
            {"9780544003415", "O Senhor dos Anéis", "J.R.R. Tolkien", "HarperCollins", "1954", "Fantasia", "Português", "5"},
            {"9788556510455", "Harry Potter e a Pedra Filosofal", "J.K. Rowling", "Rocco", "1997", "Fantasia", "Português", "4"},
            {"9788535914849", "1984", "George Orwell", "Companhia das Letras", "1949", "Ficção Científica", "Português", "3"},
            {"9788532525291", "Dom Casmurro", "Machado de Assis", "Penguin", "1899", "Literatura Brasileira", "Português", "3"},
            {"9788547001193", "O Pequeno Príncipe", "Antoine de Saint-Exupéry", "HarperCollins", "1943", "Infantil", "Português", "5"},
        };

        for (String[] b : books) {
            if (!bookRepository.existsById(b[0])) {
                Book book = new Book();
                book.setIsbn(b[0]);
                book.setTitulo(b[1]);
                book.setAutor(b[2]);
                book.setEditora(b[3]);
                book.setAnoPublicacao(Integer.parseInt(b[4]));
                book.setGenero(b[5]);
                book.setIdioma(b[6]);
                book.setTotalExemplares(Integer.parseInt(b[7]));
                book.setExemplaresDisponiveis(Integer.parseInt(b[7]));
                Book savedBook = bookRepository.save(book);

                // Create book copies
                for (int i = 0; i < Integer.parseInt(b[7]); i++) {
                    BookCopy copy = new BookCopy();
                    copy.setBook(savedBook);
                    copy.setCodigoBarras(b[0] + "-" + (i + 1));
                    copy.setStatus(CopyStatus.DISPONIVEL);
                    copy.setCondicao(CopyCondition.NOVO);
                    bookCopyRepository.save(copy);
                }
            }
        }
    }

    private void seedLoans() {
        if (loanRepository.count() == 0) {
            Student student1 = studentRepository.findById("2024001").orElseThrow();
            Student student2 = studentRepository.findById("2024002").orElseThrow();
            Book book1 = bookRepository.findById("9780134685991").orElseThrow();
            Book book2 = bookRepository.findById("9788575225639").orElseThrow();
            User librarian = userRepository.findByUsername("bibliotecario").orElseThrow();
            
            // Buscar exemplares disponíveis
            BookCopy copy1 = bookCopyRepository.findByCodigoBarras(book1.getIsbn() + "-1").orElseThrow();
            BookCopy copy2 = bookCopyRepository.findByCodigoBarras(book2.getIsbn() + "-1").orElseThrow();
            BookCopy copy3 = bookCopyRepository.findByCodigoBarras(book2.getIsbn() + "-2").orElseThrow();

            // Active loan
            Loan loan1 = new Loan();
            loan1.setStudent(student1);
            loan1.setBook(book1);
            loan1.setCopy(copy1);
            loan1.setBibliotecario(librarian);
            loan1.setDataEmprestimo(LocalDateTime.now().minusDays(5));
            loan1.setDataDevolucaoPrevista(LocalDate.now().plusDays(9));
            loan1.setStatus(LoanStatus.ATIVO);
            loan1.setRenovacoes(0);
            loan1.setValorMulta(BigDecimal.ZERO);
            loanRepository.save(loan1);

            // Overdue loan
            Loan loan2 = new Loan();
            loan2.setStudent(student2);
            loan2.setBook(book2);
            loan2.setCopy(copy2);
            loan2.setBibliotecario(librarian);
            loan2.setDataEmprestimo(LocalDateTime.now().minusDays(20));
            loan2.setDataDevolucaoPrevista(LocalDate.now().minusDays(6));
            loan2.setStatus(LoanStatus.ATRASADO);
            loan2.setRenovacoes(1);
            loan2.setValorMulta(new BigDecimal("6.00"));
            loanRepository.save(loan2);

            // Returned loan
            Loan loan3 = new Loan();
            loan3.setStudent(student1);
            loan3.setBook(book2);
            loan3.setCopy(copy3);
            loan3.setBibliotecario(librarian);
            loan3.setDataEmprestimo(LocalDateTime.now().minusDays(30));
            loan3.setDataDevolucaoPrevista(LocalDate.now().minusDays(16));
            loan3.setDataDevolucaoEfetiva(LocalDateTime.now().minusDays(15));
            loan3.setStatus(LoanStatus.DEVOLVIDO);
            loan3.setRenovacoes(0);
            loan3.setValorMulta(BigDecimal.ZERO);
            loanRepository.save(loan3);
        }
    }

    private void seedReservations() {
        if (reservationRepository.count() == 0) {
            Student student = studentRepository.findById("2024003").orElseThrow();
            Book book = bookRepository.findById("9780134685991").orElseThrow();

            Reservation reservation = new Reservation();
            reservation.setStudent(student);
            reservation.setBook(book);
            reservation.setPosicaoFila(1);
            reservation.setStatus(ReservationStatus.ATIVA);
            reservation.setDataReserva(LocalDateTime.now().minusDays(2));
            reservation.setDataExpiracao(LocalDate.now().plusDays(5));
            reservationRepository.save(reservation);
        }
    }
}
