package com.wisely.library.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class InvalidSortFieldException extends RuntimeException {
    
    private final String invalidField;
    private final List<String> allowedFields;
    
    public InvalidSortFieldException(String invalidField, List<String> allowedFields) {
        super(String.format("Campo de ordenação inválido: '%s'. Campos permitidos: %s", 
                invalidField, String.join(", ", allowedFields)));
        this.invalidField = invalidField;
        this.allowedFields = allowedFields;
    }
}
