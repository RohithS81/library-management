package com.library.mapper;

import com.library.dto.response.BorrowRecordResponse;
import com.library.entity.BorrowRecord;
import org.springframework.stereotype.Component;

@Component
public class BorrowRecordMapper {

    public BorrowRecordResponse toResponse(BorrowRecord record) {
        return BorrowRecordResponse.builder()
                .id(record.getId())
                .bookId(record.getBook().getId())
                .bookTitle(record.getBook().getTitle())
                .clientId(record.getUser().getId())
                .clientName(record.getUser().getName())
                .borrowDate(record.getBorrowDate())
                .returnDate(record.getReturnDate())
                .build();
    }
}
