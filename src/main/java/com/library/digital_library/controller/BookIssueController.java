package com.library.digital_library.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.library.digital_library.exception.LibraryApplicationException;
import com.library.digital_library.model.BookIssue;
import com.library.digital_library.repository.BookRepository;
import com.library.digital_library.repository.StudentRepository;
import com.library.digital_library.service.BookIssueService;

@Controller
public class BookIssueController {

    private final BookIssueService bookIssueService;
    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;

    public BookIssueController(
            BookIssueService bookIssueService,
            BookRepository bookRepository,
            StudentRepository studentRepository) {
        this.bookIssueService = bookIssueService;
        this.bookRepository = bookRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/issue-books")
    public String issueBooks(Model model) {
        model.addAttribute("books", bookRepository.findAll());
        model.addAttribute("students", studentRepository.findAll());
        model.addAttribute("activeIssues", bookIssueService.getActiveIssues());
        return "issue-books";
    }

    @PostMapping("/issue-books")
    public String issueBook(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) String issueDate,
            @RequestParam(required = false) String dueDate,
            RedirectAttributes redirectAttributes) throws LibraryApplicationException {
        bookIssueService.issueBook(studentId, bookId, issueDate, dueDate);
        redirectAttributes.addFlashAttribute("success", "Book issued successfully.");
        return "redirect:/issue-books";
    }

    @GetMapping("/return-books")
    public String returnBooks(
            @RequestParam(required = false) Long returnedId,
            Model model) throws LibraryApplicationException {
        model.addAttribute("activeIssues", bookIssueService.getActiveIssues());
        if (returnedId != null) {
            BookIssue returnedIssue = bookIssueService.getIssueById(returnedId);
            if (returnedIssue.isReturned()) {
                model.addAttribute("returnedIssue", returnedIssue);
            }
        }
        return "return-books";
    }

    @PostMapping("/return-books/{id}")
    public String returnBook(
            @PathVariable Long id,
            @RequestParam(required = false) String actualReturnDate,
            RedirectAttributes redirectAttributes) throws LibraryApplicationException {
        BookIssue returnedIssue = bookIssueService.returnBook(id, actualReturnDate);
        redirectAttributes.addFlashAttribute("success", "Book returned successfully.");
        redirectAttributes.addAttribute("returnedId", returnedIssue.getId());
        return "redirect:/return-books";
    }
}
