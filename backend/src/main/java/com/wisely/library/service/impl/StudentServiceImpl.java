package com.wisely.library.service.impl;

import com.wisely.library.dto.StudentRequestDTO;
import com.wisely.library.dto.StudentResponseDTO;
import com.wisely.library.entity.Student;
import com.wisely.library.enums.StudentStatus;
import com.wisely.library.exception.BusinessException;
import com.wisely.library.exception.ResourceNotFoundException;
import com.wisely.library.repository.LoanRepository;
import com.wisely.library.repository.StudentRepository;
import com.wisely.library.service.StudentService;
import com.wisely.library.util.SortValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final LoanRepository loanRepository;

    @Override
    @Transactional
    public StudentResponseDTO createStudent(StudentRequestDTO request) {
        if (studentRepository.existsById(request.getMatricula())) {
            throw new BusinessException("Matrícula já existe");
        }
        if (studentRepository.existsByCpf(request.getCpf())) {
            throw new BusinessException("CPF já cadastrado");
        }
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email já cadastrado");
        }

        Student student = Student.builder()
                .matricula(request.getMatricula())
                .nome(request.getNome())
                .cpf(request.getCpf())
                .email(request.getEmail())
                .telefone(request.getTelefone())
                .dataNascimento(request.getDataNascimento())
                .endereco(request.getEndereco())
                .curso(request.getCurso())
                .status(StudentStatus.valueOf(request.getStatus()))
                .build();

        student = studentRepository.save(student);
        return toResponseDTO(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentByMatricula(String matricula) {
        Student student = studentRepository.findById(matricula)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno", "matrícula", matricula));
        return toResponseDTO(student);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponseDTO> getAllStudents(String search, String status, String curso, Pageable pageable) {
        SortValidator.validateStudentSort(pageable);
        StudentStatus studentStatus = status != null ? StudentStatus.valueOf(status) : null;
        return studentRepository.findWithFilters(search, studentStatus, curso, pageable)
                .map(this::toResponseDTO);
    }

    @Override
    @Transactional
    public StudentResponseDTO updateStudent(String matricula, StudentRequestDTO request) {
        Student student = studentRepository.findById(matricula)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno", "matrícula", matricula));

        student.setNome(request.getNome());
        student.setTelefone(request.getTelefone());
        student.setDataNascimento(request.getDataNascimento());
        student.setEndereco(request.getEndereco());
        student.setCurso(request.getCurso());
        if (request.getStatus() != null) {
            student.setStatus(StudentStatus.valueOf(request.getStatus()));
        }

        student = studentRepository.save(student);
        return toResponseDTO(student);
    }

    @Override
    @Transactional
    public void deleteStudent(String matricula) {
        Student student = studentRepository.findById(matricula)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno", "matrícula", matricula));
        
        if (loanRepository.hasActiveLoans(matricula)) {
            throw new BusinessException("Não é possível excluir aluno com empréstimos ativos");
        }
        
        studentRepository.delete(student);
    }

    private StudentResponseDTO toResponseDTO(Student student) {
        StudentResponseDTO dto = new StudentResponseDTO();
        dto.setMatricula(student.getMatricula());
        dto.setNome(student.getNome());
        dto.setCpf(student.getCpf());
        dto.setEmail(student.getEmail());
        dto.setTelefone(student.getTelefone());
        dto.setDataNascimento(student.getDataNascimento());
        dto.setEndereco(student.getEndereco());
        dto.setCurso(student.getCurso());
        dto.setStatus(student.getStatus().name());
        dto.setCreatedAt(student.getCreatedAt());
        dto.setEmprestimosAtivos(loanRepository.countActiveByStudent(student.getMatricula()));
        return dto;
    }
}
