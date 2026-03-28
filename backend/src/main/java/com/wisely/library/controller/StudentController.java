package com.wisely.library.controller;

import com.wisely.library.dto.StudentRequestDTO;
import com.wisely.library.dto.StudentResponseDTO;
import com.wisely.library.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Alunos", description = "Gerenciamento de alunos")
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Listar alunos", description = "Retorna lista paginada de alunos")
    public ResponseEntity<Page<StudentResponseDTO>> getAllStudents(
            @Parameter(description = "Busca por nome, matrícula ou CPF") @RequestParam(required = false) String search,
            @Parameter(description = "Filtrar por status") @RequestParam(required = false) String status,
            @Parameter(description = "Filtrar por curso") @RequestParam(required = false) String curso,
            Pageable pageable) {
        return ResponseEntity.ok(studentService.getAllStudents(search, status, curso, pageable));
    }

    @GetMapping("/{matricula}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Buscar aluno por matrícula", description = "Retorna detalhes de um aluno")
    public ResponseEntity<StudentResponseDTO> getStudentByMatricula(@PathVariable String matricula) {
        return ResponseEntity.ok(studentService.getStudentByMatricula(matricula));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Cadastrar aluno", description = "Cria um novo aluno")
    public ResponseEntity<StudentResponseDTO> createStudent(@Valid @RequestBody StudentRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(request));
    }

    @PutMapping("/{matricula}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Atualizar aluno", description = "Atualiza dados de um aluno")
    public ResponseEntity<StudentResponseDTO> updateStudent(
            @PathVariable String matricula,
            @Valid @RequestBody StudentRequestDTO request) {
        return ResponseEntity.ok(studentService.updateStudent(matricula, request));
    }

    @DeleteMapping("/{matricula}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Excluir aluno", description = "Remove um aluno do sistema")
    public ResponseEntity<Void> deleteStudent(@PathVariable String matricula) {
        studentService.deleteStudent(matricula);
        return ResponseEntity.noContent().build();
    }
}
