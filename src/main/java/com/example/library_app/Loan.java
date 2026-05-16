package com.example.library_app;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Loan {

    //Id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id",nullable = false)
    private Book book;

    private String borrowerName;
    private LocalDate loanDate;

    protected Loan(){} // JPA constructor

    public Loan(Book book , String borrowerName , LocalDate loanDate){
        this.book = book;
        this.borrowerName = borrowerName;
        this.loanDate = loanDate;
    }

    // Getter
    public Long getId() {return id;}
    public String getBorrowerName(){return borrowerName;}    
}
