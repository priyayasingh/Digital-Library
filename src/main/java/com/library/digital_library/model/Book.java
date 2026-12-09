package com.library.digital_library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Book title is required.")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Author name is required.")
    @Column(nullable = false)
    private String author;

    @NotBlank(message = "ISBN is required.")
    @Pattern(regexp = "(?:[0-9]{9}[0-9X]|[0-9]{13})",
            message = "Enter a valid ISBN-10 or ISBN-13.")
    @Column(nullable = false, unique = true)
    private String isbn;

    @Min(value = 1, message = "Total copies must be greater than zero.")
    private int totalCopies;

    @Min(value = 0, message = "Available copies cannot be negative.")
    private int availableCopies;

    public Book() {
    }

    public Book(String title, String author, String isbn,
                int totalCopies, int availableCopies) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }
}
