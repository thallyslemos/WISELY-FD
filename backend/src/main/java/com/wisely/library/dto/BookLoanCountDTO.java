package com.wisely.library.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookLoanCountDTO {
    private BookResponseDTO livro;
    private Long count;
}
