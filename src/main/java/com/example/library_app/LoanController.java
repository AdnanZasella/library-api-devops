package com.example.library_app;

import com.example.library_app.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<?> borrowBook(@Valid @RequestBody LoanRequest request) {
        try {
            loanService.borrowBook(request.getBookId(), request.getBorrowerName());
            return ResponseEntity.ok().body(Map.of("message", "Book Borrowed Successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }
}
