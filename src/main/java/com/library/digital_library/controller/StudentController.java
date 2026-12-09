package com.library.digital_library.controller;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import com.library.digital_library.model.Student;
import com.library.digital_library.exception.DuplicateUSNException;
import com.library.digital_library.exception.InvalidInputException;
import com.library.digital_library.exception.StudentNotFoundException;
import com.library.digital_library.repository.StudentRepository;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/students")
    public String students(Model model) {
        model.addAttribute("students", studentRepository.findAll());
        return "students";
    }

    @PostMapping("/students/add")
    public String addStudent(
            @RequestParam(required = false) @NotBlank(message = "Student name is required.") String name,
            @RequestParam(required = false) @NotBlank(message = "USN is required.") String usn,
            @RequestParam(required = false) @NotBlank(message = "Department is required.") String department,
            RedirectAttributes redirectAttributes)
            throws InvalidInputException, DuplicateUSNException {

        String cleanedUsn = usn.trim();
        if (!cleanedUsn.matches("[A-Za-z0-9-]{5,20}")) {
            throw new InvalidInputException("USN must contain 5 to 20 letters, numbers, or hyphens.");
        }

        String normalizedUsn = cleanedUsn.toUpperCase(Locale.ROOT);
        if (studentRepository.existsByUsnIgnoreCase(normalizedUsn)) {
            throw new DuplicateUSNException(normalizedUsn);
        }

        Student student = new Student(name.trim(), normalizedUsn, department.trim());
        try {
            studentRepository.saveAndFlush(student);
        } catch (DataAccessException ex) {
            if (studentRepository.existsByUsnIgnoreCase(normalizedUsn)) {
                throw new DuplicateUSNException(normalizedUsn, ex);
            }
            throw ex;
        }
        redirectAttributes.addFlashAttribute("success", "Student registered successfully.");
        return "redirect:/students";
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes)
            throws StudentNotFoundException, InvalidInputException {
        if (id == null || id <= 0) {
            throw new InvalidInputException("Student ID must be a positive number.");
        }
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        studentRepository.delete(student);
        redirectAttributes.addFlashAttribute("success", "Student deleted successfully.");
        return "redirect:/students";
    }
}