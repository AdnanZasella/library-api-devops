package com.example.library_app.repository;
import com.example.library_app.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author,Long> { }
