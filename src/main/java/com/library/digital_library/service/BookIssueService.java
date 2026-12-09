package com.library.digital_library.service;

import java.util.Calendar;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.digital_library.exception.BookAlreadyReturnedException;
import com.library.digital_library.exception.BookIssueNotFoundException;
import com.library.digital_library.exception.BookNotFoundException;
import com.library.digital_library.exception.InvalidDateException;
import com.library.digital_library.exception.InvalidInputException;
import com.library.digital_library.exception.LibraryApplicationException;
import com.library.digital_library.exception.NoAvailableCopiesException;
import com.library.digital_library.exception.StudentNotFoundException;
import com.library.digital_library.model.Book;
import com.library.digital_library.model.BookIssue;
import com.library.digital_library.model.LibraryRecord;
import com.library.digital_library.model.Student;
import com.library.digital_library.repository.BookIssueRepository;
import com.library.digital_library.repository.BookRepository;
import com.library.digital_library.repository.StudentRepository;

@Service
public class BookIssueService {

    private final BookIssueRepository issueRepository;
    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;
    private final LibraryRecordService libraryRecordService;
    private final FineCalculator fineCalculator;

    public BookIssueService(
            BookIssueRepository issueRepository,
            BookRepository bookRepository,
            StudentRepository studentRepository,
            LibraryRecordService libraryRecordService,
            FineCalculator fineCalculator) {
        this.issueRepository = issueRepository;
        this.bookRepository = bookRepository;
        this.studentRepository = studentRepository;
        this.libraryRecordService = libraryRecordService;
        this.fineCalculator = fineCalculator;
    }

    @Transactional(readOnly = true)
    public List<BookIssue> getActiveIssues() {
        return issueRepository.findByReturnedFalseOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public BookIssue getIssueById(Long id) throws InvalidInputException, BookIssueNotFoundException {
        validateId(id);
        return issueRepository.findById(id)
                .orElseThrow(() -> new BookIssueNotFoundException(id));
    }

    @Transactional(rollbackFor = LibraryApplicationException.class)
    public BookIssue issueBook(
            Long studentId,
            Long bookId,
            String issueDateText,
            String dueDateText)
            throws LibraryApplicationException {
        validateId(studentId);
        validateId(bookId);

        Calendar issueDate = CalendarDateParser.parse(issueDateText, "Issue date");
        Calendar dueDate = CalendarDateParser.parse(dueDateText, "Due date");
        if (fineCalculator.isBefore(dueDate, issueDate)) {
            throw new InvalidDateException("Due date cannot be earlier than the issue date.");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
        if (book.getAvailableCopies() <= 0) {
            throw new NoAvailableCopiesException(book.getTitle());
        }
        if (issueRepository.existsByBookAndStudentAndReturnedFalse(book, student)) {
            throw new InvalidInputException("This student already has an active issue for this book.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        BookIssue issue = new BookIssue();
        issue.setStudent(student);
        issue.setBook(book);
        issue.setIssueDate(issueDate);
        issue.setDueDate(dueDate);
        issue.setReturned(false);
        issue.setLateDays(0);
        issue.setFine(0);
        return issueRepository.saveAndFlush(issue);
    }

    @Transactional(rollbackFor = LibraryApplicationException.class)
    public BookIssue returnBook(Long id, String actualReturnDateText)
            throws LibraryApplicationException {
        validateId(id);
        Calendar actualReturnDate = CalendarDateParser.parse(actualReturnDateText, "Actual return date");

        BookIssue issue = issueRepository.findById(id)
                .orElseThrow(() -> new BookIssueNotFoundException(id));
        if (issue.isReturned()) {
            throw new BookAlreadyReturnedException(id);
        }
        if (fineCalculator.isBefore(actualReturnDate, issue.getIssueDate())) {
            throw new InvalidDateException("Actual return date cannot be earlier than the issue date.");
        }

        long lateDays = fineCalculator.calculateLateDaysForBookReturn(issue.getDueDate(), actualReturnDate);
        long fine = fineCalculator.calculateFineForBookReturn(issue.getDueDate(), actualReturnDate);

        Book book = issue.getBook();
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new InvalidInputException("Book availability is inconsistent; the book cannot be returned.");
        }
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        issue.setActualReturnDate(actualReturnDate);
        issue.setReturned(true);
        issue.setLateDays(lateDays);
        issue.setFine(fine);
        issueRepository.save(issue);

        LibraryRecord record = new LibraryRecord();
        Student student = issue.getStudent();
        record.setStudentId(student.getUsn());
        record.setStudentName(student.getName());
        record.setBookId(book.getId().toString());
        record.setBookTitle(book.getTitle());
        record.setIssueDate(issue.getIssueDate());
        record.setDueDate(issue.getDueDate());
        record.setReturnDate(actualReturnDate);
        record.setLateDays(lateDays);
        record.setFine(fine);
        libraryRecordService.saveRecord(record);

        return issue;
    }

    private void validateId(Long id) throws InvalidInputException {
        if (id == null || id <= 0) {
            throw new InvalidInputException("The selected record ID must be a positive number.");
        }
    }
}
