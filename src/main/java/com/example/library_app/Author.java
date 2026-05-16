package com.example.library_app;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Author implements Serializable {

    // Define our columns or attributer
    // ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(mappedBy = "author" , cascade = CascadeType.ALL)
    private List<Book> books = new ArrayList<>();// This will Tell JPA that Book Entity will manage the relation

    protected Author(){} // for JPA as well

    public Author(String name){this.name = name;}

    // Getters
    public Long getId() {return id;}
    public String getName() {return name;}
}
