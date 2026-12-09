package com.library.digital_library.model;

import java.util.Calendar;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "library_records")
public class LibraryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Student USN is required.")
    @Column(nullable = false)
    private String studentId;

    @NotBlank(message = "Student name is required.")
    @Column(nullable = false)
    private String studentName;

    @NotBlank(message = "Book ID is required.")
    @Column(nullable = false)
    private String bookId;

    @NotBlank(message = "Book title is required.")
    @Column(nullable = false)
    private String bookTitle;

    @NotNull(message = "Issue date is required.")
    @Temporal(TemporalType.DATE)
    private Calendar issueDate;

    @NotNull(message = "Due date is required.")
    @Temporal(TemporalType.DATE)
    private Calendar dueDate;

    @NotNull(message = "Return date is required.")
    @Temporal(TemporalType.DATE)
    private Calendar returnDate;

    @PositiveOrZero(message = "Late days cannot be negative.")
    private long lateDays;

    @PositiveOrZero(message = "Fine cannot be negative.")
    private long fine;

    // Default constructor
    public LibraryRecord() {
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public Calendar getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(Calendar issueDate) {
        this.issueDate = issueDate;
    }

    public Calendar getDueDate() {
        return dueDate;
    }

    public void setDueDate(Calendar dueDate) {
        this.dueDate = dueDate;
    }

    public Calendar getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Calendar returnDate) {
        this.returnDate = returnDate;
    }

    public long getLateDays() {
        return lateDays;
    }

    public void setLateDays(long lateDays) {
        this.lateDays = lateDays;
    }

    public long getFine() {
        return fine;
    }

    public void setFine(long fine) {
        this.fine = fine;
    }
}