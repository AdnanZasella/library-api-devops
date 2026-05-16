package com.example.library_app.service;

import com.example.library_app.Book;
import com.example.library_app.repository.BookRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    @Cacheable(value = "books", key = "#id")
    public Book getBookById(Long id) {
        System.out.println("[CACHE MISS] Fetching book " + id + " from DATABASE");
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
    }

    public Book getBookByIdNoCache(Long id) {
        System.out.println("[NO CACHE] Fetching book " + id + " from DATABASE");
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
    }
}
