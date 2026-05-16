package com.example.library_app;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class LoanRequest {

    @NotNull(message = "bookId is required")
    @Min(value = 1, message = "bookId must be at least 1")
    private Long bookId;

    @NotBlank(message = "borrowerName cannot be empty")
    private String borrowerName;

    public Long getBookId() { return bookId; }
    public String getBorrowerName() { return borrowerName; }
}
