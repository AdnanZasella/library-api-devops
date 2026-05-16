package com.example.library_app.repository;
import com.example.library_app.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan,Long> { } 
