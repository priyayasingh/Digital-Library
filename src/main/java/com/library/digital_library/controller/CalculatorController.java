package com.library.digital_library.controller;

import java.util.Calendar;

import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.library.digital_library.exception.InvalidDateException;
import com.library.digital_library.exception.InvalidInputException;
import com.library.digital_library.exception.LibraryRecordNotFoundException;
import com.library.digital_library.model.LibraryRecord;
import com.library.digital_library.service.CalendarDateParser;
import com.library.digital_library.service.FineCalculator;
import com.library.digital_library.service.LibraryRecordService;

@Controller
@Validated
public class CalculatorController {

    private final FineCalculator fineCalculator;
    private final LibraryRecordService libraryRecordService;

    public CalculatorController(
            FineCalculator fineCalculator,
            LibraryRecordService libraryRecordService) {
        this.fineCalculator = fineCalculator;
        this.libraryRecordService = libraryRecordService;
    }

    @GetMapping("/calculator")
    public String calculator() {
        return "calculator";
    }

    @PostMapping("/calculate")
    public String calculate(
            @RequestParam(required = false)
            @NotBlank(message = "Student USN is required.") String studentId,
            @RequestParam(required = false)
            @NotBlank(message = "Student name is required.") String studentName,
            @RequestParam(required = false)
            @NotBlank(message = "Book ID is required.") String bookId,
            @RequestParam(required = false)
            @NotBlank(message = "Book title is required.") String bookTitle,
            @RequestParam(required = false) String dueDate,
            @RequestParam(required = false) String returnDate,
            RedirectAttributes redirectAttributes)
            throws InvalidDateException, InvalidInputException {

        Calendar parsedDueDate = CalendarDateParser.parse(dueDate, "Due date");
        Calendar parsedReturnDate = CalendarDateParser.parse(returnDate, "Return date");
        long lateDays = fineCalculator.calculateLateDays(parsedDueDate, parsedReturnDate);
        long fine = fineCalculator.calculateFine(parsedDueDate, parsedReturnDate);

        LibraryRecord record = new LibraryRecord();
        record.setStudentId(studentId.trim());
        record.setStudentName(studentName.trim());
        record.setBookId(bookId.trim());
        record.setBookTitle(bookTitle.trim());
        record.setIssueDate(today());
        record.setDueDate(parsedDueDate);
        record.setReturnDate(parsedReturnDate);
        record.setLateDays(lateDays);
        record.setFine(fine);

        LibraryRecord savedRecord = libraryRecordService.saveRecord(record);
        redirectAttributes.addFlashAttribute("success", "Fine receipt created successfully.");
        return "redirect:/fine-receipt/" + savedRecord.getId();
    }

    @GetMapping("/fine-receipt/{id}")
    public String fineReceipt(@PathVariable Long id, Model model)
            throws InvalidInputException, LibraryRecordNotFoundException {
        model.addAttribute("record", libraryRecordService.getRecordById(id));
        return "fine-result";
    }

    private Calendar today() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        return today;
    }
}
