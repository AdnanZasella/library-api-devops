package com.example.library_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

import com.example.library_app.repository.AuthorRepository;
import com.example.library_app.repository.BookRepository;

import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
@EnableCaching
public class LibraryAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(LibraryAppApplication.class, args);
	}

	@Bean
	public CommandLineRunner localData(BookRepository bookRepo , AuthorRepository authorRepo){
		return args -> {
			Author author = authorRepo.save(new Author("George Orwell"));
			bookRepo.save(new Book("1984",author));
		};
	}


}
