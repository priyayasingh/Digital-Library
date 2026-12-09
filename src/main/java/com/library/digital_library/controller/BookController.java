package com.library.digital_library.controller;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import com.library.digital_library.model.Book;
import com.library.digital_library.exception.BookNotFoundException;
import com.library.digital_library.exception.InvalidBookCopiesException;
import com.library.digital_library.exception.InvalidInputException;
import com.library.digital_library.repository.BookRepository;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class BookController {

    private final BookRepository bookRepository;

    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @GetMapping("/books")
    public String books(Model model) {
        model.addAttribute("books", bookRepository.findAll());
        return "books";
    }

    @PostMapping("/books/add")
    public String addBook(
            @RequestParam(required = false) @NotBlank(message = "Book title is required.") String title,
            @RequestParam(required = false) @NotBlank(message = "Author name is required.") String author,
            @RequestParam(required = false) @NotBlank(message = "ISBN is required.") String isbn,
            @RequestParam(required = false) Integer totalCopies,
            RedirectAttributes redirectAttributes)
            throws InvalidInputException, InvalidBookCopiesException {

        if (totalCopies == null || totalCopies <= 0) {
            throw new InvalidBookCopiesException(totalCopies == null ? 0 : totalCopies);
        }

        String normalizedIsbn = normalizeIsbn(isbn);
        if (!isValidIsbn(normalizedIsbn)) {
            throw new InvalidInputException("Enter a valid ISBN-10 or ISBN-13.");
        }
        if (bookRepository.existsByIsbnIgnoreCase(normalizedIsbn)) {
            throw new InvalidInputException("A book with this ISBN already exists.");
        }

        Book book = new Book(title.trim(), author.trim(), normalizedIsbn, totalCopies, totalCopies);
        try {
            bookRepository.saveAndFlush(book);
        } catch (DataAccessException ex) {
            if (bookRepository.existsByIsbnIgnoreCase(normalizedIsbn)) {
                throw new InvalidInputException("A book with this ISBN already exists.", ex);
            }
            throw ex;
        }

        redirectAttributes.addFlashAttribute("success", "Book added successfully.");
        return "redirect:/books";
    }

    @PostMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes)
            throws BookNotFoundException, InvalidInputException {
        if (id == null || id <= 0) {
            throw new InvalidInputException("Book ID must be a positive number.");
        }
        Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        bookRepository.delete(book);
        redirectAttributes.addFlashAttribute("success", "Book deleted successfully.");
        return "redirect:/books";
    }

    private String normalizeIsbn(String isbn) {
        return isbn.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }

    private boolean isValidIsbn(String isbn) {
        if (isbn.matches("[0-9]{9}[0-9X]")) {
            int sum = 0;
            for (int index = 0; index < 10; index++) {
                char character = isbn.charAt(index);
                int value = character == 'X' ? 10 : character - '0';
                sum += value * (10 - index);
            }
            return sum % 11 == 0;
        }

        if (isbn.matches("[0-9]{13}")) {
            int sum = 0;
            for (int index = 0; index < 13; index++) {
                sum += (isbn.charAt(index) - '0') * (index % 2 == 0 ? 1 : 3);
            }
            return sum % 10 == 0;
        }

        return false;
    }
}