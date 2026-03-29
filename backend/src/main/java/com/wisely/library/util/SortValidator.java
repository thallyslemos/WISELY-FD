package com.wisely.library.util;

import com.wisely.library.exception.InvalidSortFieldException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

public class SortValidator {
    
    public static final Set<String> BOOK_SORT_FIELDS = Set.of(
            "titulo", "autor", "isbn", "anoPublicacao", 
            "genero", "exemplaresDisponiveis", "createdAt", "updatedAt"
    );
    
    public static final Set<String> STUDENT_SORT_FIELDS = Set.of(
            "nome", "matricula", "cpf", "email", "curso", 
            "status", "dataNascimento", "createdAt", "updatedAt"
    );
    
    public static final Set<String> USER_SORT_FIELDS = Set.of(
            "username", "email", "active", "createdAt", "updatedAt", "lastLogin"
    );
    
    public static final Set<String> LOAN_SORT_FIELDS = Set.of(
            "dataEmprestimo", "dataDevolucaoPrevista", "dataDevolucaoEfetiva",
            "status", "valorMulta", "renovacoes", "createdAt"
    );
    
    public static final Set<String> RESERVATION_SORT_FIELDS = Set.of(
            "dataReserva", "dataExpiracao", "posicaoFila", "status", "createdAt"
    );
    
    public static void validateSort(Pageable pageable, Set<String> allowedFields) {
        if (pageable.getSort().isEmpty()) {
            return;
        }
        
        for (Sort.Order order : pageable.getSort()) {
            String property = order.getProperty();
            if (!allowedFields.contains(property)) {
                throw new InvalidSortFieldException(property, allowedFields.stream().toList());
            }
        }
    }
    
    public static void validateBookSort(Pageable pageable) {
        validateSort(pageable, BOOK_SORT_FIELDS);
    }
    
    public static void validateStudentSort(Pageable pageable) {
        validateSort(pageable, STUDENT_SORT_FIELDS);
    }
    
    public static void validateUserSort(Pageable pageable) {
        validateSort(pageable, USER_SORT_FIELDS);
    }
    
    public static void validateLoanSort(Pageable pageable) {
        validateSort(pageable, LOAN_SORT_FIELDS);
    }
    
    public static void validateReservationSort(Pageable pageable) {
        validateSort(pageable, RESERVATION_SORT_FIELDS);
    }
}
