package com.example.library_app;

import com.example.library_app.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<?> getAllBooks(@PageableDefault(size = 10) Pageable pageable) {
        Page<Book> page = bookService.getAllBooks(pageable);
        return ResponseEntity.ok(Map.of(
            "books", page.getContent().stream().map(book -> Map.of(
                "id", book.getId(),
                "title", book.getTitle(),
                "currentlyLoaned", book.isCurrentlyLoaned()
            )).toList(),
            "currentPage", page.getNumber(),
            "totalPages", page.getTotalPages(),
            "totalBooks", page.getTotalElements()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBook(@PathVariable Long id) {
        try {
            Book book = bookService.getBookById(id);
            System.out.println("[CACHE HIT] Returning book " + id + " from REDIS");
            return ResponseEntity.ok(Map.of(
                "id", book.getId(),
                "title", book.getTitle(),
                "currentlyLoaned", book.isCurrentlyLoaned(),
                "author", book.getAuthor().getName()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}/nocache")
    public ResponseEntity<?> getBookNoCache(@PathVariable Long id) {
        try {
            Book book = bookService.getBookByIdNoCache(id);
            return ResponseEntity.ok(Map.of(
                "id", book.getId(),
                "title", book.getTitle(),
                "currentlyLoaned", book.isCurrentlyLoaned(),
                "author", book.getAuthor().getName()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }
}
