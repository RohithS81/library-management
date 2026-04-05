package com.library.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BorrowRecordResponse {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private Long clientId;
    private String clientName;
    private LocalDate borrowDate;
    private LocalDate returnDate;
}
