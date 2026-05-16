package com.example.library_app.service;
import com.example.library_app.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.library_app.Book;
import com.example.library_app.Loan;
import java.time.LocalDate;

import javax.management.RuntimeErrorException;

@Service
public class LoanService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    // constructor
    public LoanService(BookRepository bookRepository, LoanRepository loanRepository){
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    // Ensure the entire Loan service success or fail
    @Transactional
    public Loan borrowBook(long bookId , String borrowerName){
        // Grab book by ID if not found throw Exception
        Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new RuntimeException("Book not found"));
        // If found and Already loaned so we throw another exception
        if(book.isCurrentlyLoaned()){
            // Defensive Check to prevent double loan
            throw new RuntimeException("Book with Id " +  bookId + " is already loaned out");
        }
        // Case: Book is found and not borrowed
        // Update book register to be loaned
        book.setCurrentlyLoaned(true);
        // update Book repo.
        bookRepository.save(book);

        // Create new borrowing register
        Loan newLoan = new Loan(book, borrowerName, LocalDate.now());
        // save it and return it
        return loanRepository.save(newLoan);
    }    
}
