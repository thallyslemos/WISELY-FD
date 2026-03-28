package com.wisely.library.service;

import com.wisely.library.dto.StudentRequestDTO;
import com.wisely.library.dto.StudentResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {
    StudentResponseDTO createStudent(StudentRequestDTO request);
    StudentResponseDTO getStudentByMatricula(String matricula);
    Page<StudentResponseDTO> getAllStudents(String search, String status, String curso, Pageable pageable);
    StudentResponseDTO updateStudent(String matricula, StudentRequestDTO request);
    void deleteStudent(String matricula);
}
