package com.wisely.library.repository;

import com.wisely.library.entity.Student;
import com.wisely.library.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, String> {

    Optional<Student> findByCpf(String cpf);

    boolean existsByCpf(String cpf);

    Optional<Student> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Student> findByUserId(UUID userId);

    Page<Student> findByStatus(StudentStatus status, Pageable pageable);

    @Query(value = "SELECT * FROM students s WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(s.nome) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "s.matricula LIKE CONCAT('%', :search, '%') OR " +
           "s.cpf LIKE CONCAT('%', :search, '%')) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:curso IS NULL OR :curso = '' OR LOWER(s.curso) LIKE LOWER(CONCAT('%', :curso, '%')))",
           nativeQuery = true)
    Page<Student> findWithFilters(@Param("search") String search,
                                   @Param("status") String status,
                                   @Param("curso") String curso,
                                   Pageable pageable);

    @Query("SELECT COUNT(l) > 0 FROM Loan l WHERE l.student.matricula = :matricula AND l.status = 'ATIVO'")
    boolean hasActiveLoans(@Param("matricula") String matricula);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.student.matricula = :matricula AND l.status = 'ATIVO'")
    long countActiveLoans(@Param("matricula") String matricula);
}
