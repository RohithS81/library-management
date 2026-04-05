package com.library.controller;

import com.library.dto.response.ApiResponse;
import com.library.dto.response.BorrowRecordResponse;
import com.library.service.BorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Borrow", description = "Borrow and return book endpoints")
public class BorrowController {

    private final BorrowService borrowService;

    @GetMapping("/borrow/history")
    @PreAuthorize("hasRole('LIBRARIAN')")
    @Operation(summary = "Get all borrowing history (simple list, LIBRARIAN only)")
    public ResponseEntity<ApiResponse<List<BorrowRecordResponse>>> getAllBorrowEntries() {
        List<BorrowRecordResponse> history = borrowService.getAllBorrowRecords();
        return ResponseEntity.ok(ApiResponse.success(history, "History retrieved successfully"));
    }

    @PostMapping("/books/{id}/borrow")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Borrow a book (CLIENT only)")
    public ResponseEntity<ApiResponse<BorrowRecordResponse>> borrowBook(
            @PathVariable Long id,
            Principal principal) {
        BorrowRecordResponse response = borrowService.borrowBook(id, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Book borrowed successfully"));
    }

    @PostMapping("/books/{id}/return")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Return a borrowed book (CLIENT only)")
    public ResponseEntity<ApiResponse<BorrowRecordResponse>> returnBook(
            @PathVariable Long id,
            Principal principal) {
        BorrowRecordResponse response = borrowService.returnBook(id, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Book returned successfully"));
    }
}
