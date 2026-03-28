package com.wisely.library.unit.entity;

import com.wisely.library.entity.Student;
import com.wisely.library.enums.StudentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Student Entity Tests")
class StudentTest {

    @Test
    @DisplayName("Should create student with default values")
    void shouldCreateStudentWithDefaultValues() {
        // Given & When
        Student student = new Student();
        student.setMatricula("2024001");
        student.setNome("João Silva");
        student.setEmail("joao@email.com");
        student.setCpf("12345678901");
        student.setCurso("Engenharia");
        student.setDataNascimento(LocalDate.of(2000, 5, 15));

        // Then
        assertThat(student.getMatricula()).isEqualTo("2024001");
        assertThat(student.getNome()).isEqualTo("João Silva");
        assertThat(student.getEmail()).isEqualTo("joao@email.com");
        assertThat(student.getCpf()).isEqualTo("12345678901");
        assertThat(student.getCurso()).isEqualTo("Engenharia");
        assertThat(student.getDataNascimento()).isEqualTo(LocalDate.of(2000, 5, 15));
        assertThat(student.getStatus()).isEqualTo(StudentStatus.ATIVO);
    }

    @Test
    @DisplayName("Should change student status")
    void shouldChangeStudentStatus() {
        // Given
        Student student = new Student();
        student.setStatus(StudentStatus.ATIVO);

        // When
        student.setStatus(StudentStatus.SUSPENSO);

        // Then
        assertThat(student.getStatus()).isEqualTo(StudentStatus.SUSPENSO);
    }

    @Test
    @DisplayName("Should check if student is active")
    void shouldCheckIfStudentIsActive() {
        // Given
        Student activeStudent = new Student();
        activeStudent.setStatus(StudentStatus.ATIVO);

        Student suspendedStudent = new Student();
        suspendedStudent.setStatus(StudentStatus.SUSPENSO);

        // Then
        assertThat(activeStudent.getStatus()).isEqualTo(StudentStatus.ATIVO);
        assertThat(suspendedStudent.getStatus()).isEqualTo(StudentStatus.SUSPENSO);
    }
}
