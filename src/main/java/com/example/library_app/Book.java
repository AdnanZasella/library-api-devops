package com.example.library_app;
import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "books")// Table SQL name
public class Book implements Serializable {

    //ID as PK
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // We created id with auto-increment as PK

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private boolean currentlyLoaned = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name= "author_id" , nullable = false)
    private Author author; // Created the actual SQL implementation for FK

    protected Book(){} // JPA requires protected/public with no-arg constructor

    public Book(String title , Author author){
        this.title = title;
        this.author = author;
    }

    // Getter & Setter
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public boolean isCurrentlyLoaned() { return currentlyLoaned; }
    public void setCurrentlyLoaned(boolean currentlyLoaned) { this.currentlyLoaned = currentlyLoaned; }
    public Author getAuthor() { return author; }    
}
