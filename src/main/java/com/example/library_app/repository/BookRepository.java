package com.example.library_app.repository;
import com.example.library_app.Book;
import org.springframework.data.jpa.repository.JpaRepository;


public interface BookRepository extends JpaRepository<Book,Long> {}
