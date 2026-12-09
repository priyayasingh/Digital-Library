package com.library.digital_library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.net.URI;

import com.library.digital_library.exception.InvalidDateException;
import com.library.digital_library.model.Book;
import com.library.digital_library.model.BookIssue;
import com.library.digital_library.model.Student;
import com.library.digital_library.repository.BookRepository;
import com.library.digital_library.repository.BookIssueRepository;
import com.library.digital_library.repository.LibraryRecordRepository;
import com.library.digital_library.repository.StudentRepository;
import com.library.digital_library.service.FineCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataAccessException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite:target/digital-library-tests.db",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=always",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
class DigitalLibraryApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookIssueRepository bookIssueRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private LibraryRecordRepository libraryRecordRepository;

    @BeforeEach
    void clearIsolatedTestDatabase() {
        bookIssueRepository.deleteAll();
        libraryRecordRepository.deleteAll();
        bookRepository.deleteAll();
        studentRepository.deleteAll();
    }

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void healthEndpointReturnsOkWhenApplicationIsReady() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    void everyLibraryPageRendersAndLoadsTheSharedStylesheet() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("/css/style.css")));
        mockMvc.perform(get("/books")).andExpect(status().isOk()).andExpect(view().name("books"));
        mockMvc.perform(get("/students")).andExpect(status().isOk()).andExpect(view().name("students"));
        mockMvc.perform(get("/issue-books")).andExpect(status().isOk()).andExpect(view().name("issue-books"));
        mockMvc.perform(get("/return-books")).andExpect(status().isOk()).andExpect(view().name("return-books"));
        mockMvc.perform(get("/calculator")).andExpect(status().isOk()).andExpect(view().name("calculator"));
        mockMvc.perform(get("/records")).andExpect(status().isOk()).andExpect(view().name("records"));
        mockMvc.perform(get("/fine-receipt/99999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));

        mockMvc.perform(get("/css/style.css"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("--burgundy: #67434a")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("@media print")));
    }

    @Test
    void homepageWorkflowLinksSupportStudentRegistrationIssueReturnAndFineReceipt() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString(
                                "class=\"process-step\" href=\"/students\"")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString(
                                "class=\"process-step\" href=\"/issue-books\"")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString(
                                "class=\"process-step\" href=\"/return-books\"")));

        mockMvc.perform(post("/students/add")
                        .param("name", "Priya Nair")
                        .param("usn", "2CR26CS321")
                        .param("department", "CSE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Student registered successfully."));
        Student student = studentRepository.findAll().get(0);

        mockMvc.perform(post("/books/add")
                        .param("title", "Applied Java")
                        .param("author", "A. Author")
                        .param("isbn", "9780132350884")
                        .param("totalCopies", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Book added successfully."));
        Book book = bookRepository.findAll().get(0);

        mockMvc.perform(get("/issue-books"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("2CR26CS321 — Priya Nair")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("Applied Java — 1 available")));
        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "01-12-2026")
                        .param("dueDate", "02-12-2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Book issued successfully."));

        BookIssue issue = bookIssueRepository.findAll().get(0);
        assertEquals(0, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
        mockMvc.perform(post("/return-books/{id}", issue.getId())
                        .param("actualReturnDate", "05-12-2026"))
                .andExpect(status().is3xxRedirection());

        BookIssue returnedIssue = bookIssueRepository.findById(issue.getId()).orElseThrow();
        assertTrue(returnedIssue.isReturned());
        assertEquals(3, returnedIssue.getLateDays());
        assertEquals(15, returnedIssue.getFine());
        assertEquals(1, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
        assertEquals(1, libraryRecordRepository.count());

        mockMvc.perform(post("/return-books/{id}", issue.getId())
                        .param("actualReturnDate", "05-12-2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Issue record with ID " + issue.getId() + " has already been returned."));
        assertEquals(1, libraryRecordRepository.count());

        Long recordId = libraryRecordRepository.findAll().get(0).getId();
        mockMvc.perform(get("/fine-receipt/{id}", recordId))
                .andExpect(status().isOk())
                .andExpect(view().name("fine-result"));
        mockMvc.perform(get("/records"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("Applied Java")));
        mockMvc.perform(get("/return-books"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString(
                                "There are no books currently issued for return.")));
    }

    @Test
    void calculationRedirectsToPersistentReceiptAndRefreshDoesNotCreateAnotherRecord() throws Exception {
        MvcResult result = mockMvc.perform(post("/calculate")
                        .param("studentId", "1CR25CS133")
                        .param("studentName", "Asha Rao")
                        .param("bookId", "BK-01")
                        .param("bookTitle", "Algorithms")
                        .param("dueDate", "30-12-2025")
                        .param("returnDate", "02-01-2026"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String location = result.getResponse().getRedirectedUrl();
        assertNotNull(location);
        String receiptPath = URI.create(location).getPath();
        assertTrue(receiptPath.matches("/fine-receipt/\\d+"));
        assertEquals(1, libraryRecordRepository.count());

        mockMvc.perform(get(receiptPath))
                .andExpect(status().isOk())
                .andExpect(view().name("fine-result"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("15</span>")));
        mockMvc.perform(get(receiptPath)).andExpect(status().isOk());

        assertEquals(1, libraryRecordRepository.count());
    }

    @Test
    void sameDayReturnCreatesReceiptWithZeroFineMessage() throws Exception {
        String receiptPath = receiptPath(mockMvc.perform(post("/calculate")
                .param("studentId", "1CR25CS133")
                .param("studentName", "Asha Rao")
                .param("bookId", "BK-02")
                .param("bookTitle", "Databases")
                .param("dueDate", "17-02-2007")
                .param("returnDate", "17-02-2007"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl());

        mockMvc.perform(get(receiptPath))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString(
                                "No fine applicable. The book was returned on time.")));
        assertEquals(0, libraryRecordRepository.findAll().get(0).getFine());
    }

    @Test
    void fiveLateDaysProducesTwentyFiveRupeeFine() throws Exception {
        String receiptPath = receiptPath(mockMvc.perform(post("/calculate")
                .param("studentId", "1CR25CS133")
                .param("studentName", "Asha Rao")
                .param("bookId", "BK-05")
                .param("bookTitle", "Networks")
                .param("dueDate", "10-12-2026")
                .param("returnDate", "15-12-2026"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl());

        mockMvc.perform(get(receiptPath))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("25</span>")));
        assertEquals(5, libraryRecordRepository.findAll().get(0).getLateDays());
        assertEquals(25, libraryRecordRepository.findAll().get(0).getFine());
    }

    @Test
    void earlierReturnDateIsRejectedWithoutSaving() throws Exception {
        MvcResult result = mockMvc.perform(post("/calculate")
                        .param("studentId", "1CR25CS133")
                        .param("studentName", "Asha Rao")
                        .param("bookId", "BK-03")
                        .param("bookTitle", "Networks")
                        .param("dueDate", "10-12-2026")
                        .param("returnDate", "08-12-2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Invalid Date! Actual return date cannot be earlier than the due date."))
                .andReturn();

        mockMvc.perform(get("/calculator").flashAttrs(result.getFlashMap()))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString(
                                "Invalid Date! Actual return date cannot be earlier than the due date.")));

        assertEquals(0, libraryRecordRepository.count());
    }

    @Test
    void unsupportedDateFormatsAreRejectedWithoutSaving() throws Exception {
        String[] invalidDates = {"10/12/2026", "2026/12/08", "2026-12-08", "abc"};
        for (String invalidDate : invalidDates) {
            MvcResult result = mockMvc.perform(post("/calculate")
                            .param("studentId", "1CR25CS133")
                            .param("studentName", "Asha Rao")
                            .param("bookId", "BK-04")
                            .param("bookTitle", "Networks")
                            .param("dueDate", invalidDate)
                            .param("returnDate", "15-12-2026"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(flash().attribute("error",
                            "Invalid Date Format! Please enter the date in DD-MM-YYYY format."))
                    .andReturn();

            mockMvc.perform(get("/calculator").flashAttrs(result.getFlashMap()))
                    .andExpect(status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                            .string(org.hamcrest.Matchers.containsString("Invalid Date Format!")));
        }

        assertEquals(0, libraryRecordRepository.count());
    }

    @Test
    void monthDayYearIsRejectedAsInvalidDateWithoutSaving() throws Exception {
        mockMvc.perform(post("/calculate")
                        .param("studentId", "1CR25CS133")
                        .param("studentName", "Asha Rao")
                        .param("bookId", "BK-04")
                        .param("bookTitle", "Networks")
                        .param("dueDate", "02-17-2007")
                        .param("returnDate", "17-02-2007"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Invalid Date! The entered calendar date does not exist."));

        assertEquals(0, libraryRecordRepository.count());
    }

    @Test
    void impossibleDateIsRejectedWithoutSaving() throws Exception {
        for (String invalidDate : new String[] {"35-12-2026", "31-02-2026"}) {
            mockMvc.perform(post("/calculate")
                        .param("studentId", "1CR25CS133")
                        .param("studentName", "Asha Rao")
                        .param("bookId", "BK-04")
                        .param("bookTitle", "Networks")
                        .param("dueDate", invalidDate)
                        .param("returnDate", "15-12-2026"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(flash().attribute("error",
                            "Invalid Date! The entered calendar date does not exist."));
        }

        assertEquals(0, libraryRecordRepository.count());
    }

    @Test
    void missingDueAndReturnDatesShowTheirOwnErrorsWithoutSaving() throws Exception {
        MvcResult dueDateResult = mockMvc.perform(post("/calculate")
                        .param("studentId", "1CR25CS133")
                        .param("studentName", "Asha Rao")
                        .param("bookId", "BK-04")
                        .param("bookTitle", "Networks")
                        .param("dueDate", "")
                        .param("returnDate", "15-12-2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Due date is required."))
                .andReturn();

        mockMvc.perform(get("/calculator").flashAttrs(dueDateResult.getFlashMap()))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("Due date is required.")));

        mockMvc.perform(post("/calculate")
                        .param("studentId", "1CR25CS133")
                        .param("studentName", "Asha Rao")
                        .param("bookId", "BK-04")
                        .param("bookTitle", "Networks")
                        .param("dueDate", "10-12-2026")
                        .param("returnDate", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Return date is required."));

        assertEquals(0, libraryRecordRepository.count());
    }

    @Test
    void fineCalculatorThrowsInvalidDateExceptionForEarlierReturn() {
        java.util.Calendar dueDate = new java.util.GregorianCalendar(2026, java.util.Calendar.DECEMBER, 10);
        java.util.Calendar returnDate = new java.util.GregorianCalendar(2026, java.util.Calendar.DECEMBER, 8);

        InvalidDateException exception = assertThrows(InvalidDateException.class,
                () -> new FineCalculator().calculateLateDays(dueDate, returnDate));
        assertEquals("Invalid Date! Actual return date cannot be earlier than the due date.",
                exception.getMessage());
    }

    @Test
    void issuingBookCreatesRelatedIssueAndDecrementsAvailableCopies() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Asha Rao", "1CR25CS133", "CSE"));
        Book book = bookRepository.saveAndFlush(
                new Book("Algorithms", "A. Author", "9780306406157", 2, 2));

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Book issued successfully."));

        Book updatedBook = bookRepository.findById(book.getId()).orElseThrow();
        BookIssue issue = bookIssueRepository.findAll().get(0);
        assertEquals(1, updatedBook.getAvailableCopies());
        assertEquals(student.getId(), issue.getStudent().getId());
        assertEquals(book.getId(), issue.getBook().getId());
        assertEquals(false, issue.isReturned());

        mockMvc.perform(get("/issue-books"))
                .andExpect(status().isOk())
                .andExpect(view().name("issue-books"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("Asha Rao")));
    }

    @Test
    void issuingUnavailableBookOrNonexistentStudentIsRejected() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Asha Rao", "1CR25CS133", "CSE"));
        Book unavailableBook = bookRepository.saveAndFlush(
                new Book("Unavailable", "A. Author", "9780306406157", 1, 0));

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", unavailableBook.getId().toString())
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "No available copies remain for book 'Unavailable'."));
        assertEquals(0, bookIssueRepository.count());
        assertEquals(0, bookRepository.findById(unavailableBook.getId()).orElseThrow().getAvailableCopies());

        Book availableBook = bookRepository.saveAndFlush(
                new Book("Available", "A. Author", "9783161484100", 1, 1));
        mockMvc.perform(post("/issue-books")
                        .param("studentId", "99999")
                        .param("bookId", availableBook.getId().toString())
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Student with ID 99999 was not found."));
        assertEquals(0, bookIssueRepository.count());
        assertEquals(1, availableBook.getAvailableCopies());
    }

    @Test
    void issueRejectsInvalidDatesAndDuplicateActiveIssues() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Asha Rao", "1CR25CS133", "CSE"));
        Book book = bookRepository.saveAndFlush(
                new Book("Algorithms", "A. Author", "9780306406157", 2, 2));

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "31-02-2026")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Invalid Date! The entered calendar date does not exist."));

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "09-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Due date cannot be earlier than the issue date."));

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Book issued successfully."));

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "11-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "This student already has an active issue for this book."));

        assertEquals(1, bookIssueRepository.count());
        assertEquals(1, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void missingBookAndInvalidReturnDatesDoNotChangeIssueOrFineRecords() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Asha Rao", "1CR25CS133", "CSE"));
        Book book = bookRepository.saveAndFlush(
                new Book("Algorithms", "A. Author", "9780306406157", 1, 1));

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", "99999")
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Book with ID 99999 was not found."));
        assertEquals(0, bookIssueRepository.count());
        assertEquals(1, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection());
        BookIssue issue = bookIssueRepository.findAll().get(0);

        mockMvc.perform(post("/return-books/{id}", issue.getId())
                        .param("actualReturnDate", "31-02-2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Invalid Date! The entered calendar date does not exist."));
        mockMvc.perform(post("/return-books/{id}", issue.getId())
                        .param("actualReturnDate", "09-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Actual return date cannot be earlier than the issue date."));
        mockMvc.perform(post("/return-books/{id}", issue.getId())
                        .param("actualReturnDate", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Actual return date is required."));

        assertEquals(false, bookIssueRepository.findById(issue.getId()).orElseThrow().isReturned());
        assertEquals(0, libraryRecordRepository.count());
        assertEquals(0, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void lateReturnSavesFineUpdatesBookAndCannotBeReturnedTwice() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Asha Rao", "1CR25CS133", "CSE"));
        Book book = bookRepository.saveAndFlush(
                new Book("Algorithms", "A. Author", "9780306406157", 1, 1));

        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection());

        BookIssue issue = bookIssueRepository.findAll().get(0);
        MvcResult result = mockMvc.perform(post("/return-books/{id}", issue.getId())
                        .param("actualReturnDate", "20-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        URI receiptUri = URI.create(result.getResponse().getRedirectedUrl());
        mockMvc.perform(get(receiptUri.getPath())
                        .param("returnedId", receiptUri.getQuery().substring("returnedId=".length())))
                .andExpect(status().isOk())
                .andExpect(view().name("return-books"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("₹25")));

        BookIssue returnedIssue = bookIssueRepository.findById(issue.getId()).orElseThrow();
        assertEquals(true, returnedIssue.isReturned());
        assertEquals(5, returnedIssue.getLateDays());
        assertEquals(25, returnedIssue.getFine());
        assertEquals(1, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
        assertEquals(1, libraryRecordRepository.count());

        mockMvc.perform(post("/return-books/{id}", issue.getId())
                        .param("actualReturnDate", "20-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Issue record with ID " + issue.getId() + " has already been returned."));
        assertEquals(1, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
        assertEquals(1, libraryRecordRepository.count());
    }

    @Test
    void onTimeEarlyReturnHasNoFineAndUnknownIssueCannotBeReturned() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Asha Rao", "1CR25CS133", "CSE"));
        Book book = bookRepository.saveAndFlush(
                new Book("Algorithms", "A. Author", "9780306406157", 1, 1));
        mockMvc.perform(post("/issue-books")
                        .param("studentId", student.getId().toString())
                        .param("bookId", book.getId().toString())
                        .param("issueDate", "10-12-2025")
                        .param("dueDate", "15-12-2025"))
                .andExpect(status().is3xxRedirection());
        BookIssue issue = bookIssueRepository.findAll().get(0);

        mockMvc.perform(post("/return-books/{id}", issue.getId())
                        .param("actualReturnDate", "12-12-2025"))
                .andExpect(status().is3xxRedirection());
        BookIssue returnedIssue = bookIssueRepository.findById(issue.getId()).orElseThrow();
        assertEquals(0, returnedIssue.getLateDays());
        assertEquals(0, returnedIssue.getFine());
        assertEquals(1, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());

        mockMvc.perform(post("/return-books/99999")
                        .param("actualReturnDate", "12-12-2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Issue record with ID 99999 was not found."));
    }

    @Test
    void invalidCopiesAndIsbnAreRejected() throws Exception {
        mockMvc.perform(post("/books/add")
                        .param("title", "Test Book")
                        .param("author", "Test Author")
                        .param("isbn", "9780306406157")
                        .param("totalCopies", "-1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Book copies must be greater than zero; received -1."));

        mockMvc.perform(post("/books/add")
                        .param("title", "Invalid ISBN")
                        .param("author", "Test Author")
                        .param("isbn", "not-an-isbn")
                        .param("totalCopies", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "Enter a valid ISBN-10 or ISBN-13."));

        assertEquals(0, bookRepository.count());
    }

    @Test
    void booksCanBeAddedAndDeletedAndMissingBookProducesCustomError() throws Exception {
        mockMvc.perform(post("/books/add")
                        .param("title", "Algorithms")
                        .param("author", "A. Author")
                        .param("isbn", "9780306406157")
                        .param("totalCopies", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Book added successfully."));

        assertEquals(1, bookRepository.count());
        Book book = bookRepository.findAll().get(0);
        assertNotNull(book);
        assertEquals(3, book.getAvailableCopies());

        mockMvc.perform(post("/books/delete/{id}", book.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Book deleted successfully."));
        assertEquals(0, bookRepository.count());

        mockMvc.perform(post("/books/delete/99999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Book with ID 99999 was not found."));
    }

    @Test
    void studentUsnIsUniqueInApplicationAndDatabase() throws Exception {
        studentRepository.saveAndFlush(new Student("Asha Rao", "1CR25CS133", "CSE"));

        mockMvc.perform(post("/students/add")
                        .param("name", "Duplicate Student")
                        .param("usn", "1cr25cs133")
                        .param("department", "CSE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error",
                        "A student with USN 1CR25CS133 is already registered."));
        assertEquals(1, studentRepository.count());

        assertThrows(DataAccessException.class,
                () -> studentRepository.saveAndFlush(
                        new Student("Direct Duplicate", "1CR25CS133", "CSE")));
        assertEquals(1, studentRepository.count());
    }

    @Test
    void studentsCanBeDeletedAndMissingStudentProducesCustomError() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Asha Rao", "1CR25CS133", "CSE"));

        mockMvc.perform(post("/students/delete/{id}", student.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Student deleted successfully."));
        assertEquals(0, studentRepository.count());

        mockMvc.perform(post("/students/delete/99999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Student with ID 99999 was not found."));
    }

    @Test
    void missingReceiptUsesGlobalNotFoundPageAndMissingDeleteRedirectsWithMessage() throws Exception {
        mockMvc.perform(get("/fine-receipt/99999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));

        mockMvc.perform(post("/records/delete/99999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute(
                        "error", "Library record with ID 99999 was not found."));
    }

    private String receiptPath(String location) {
        assertNotNull(location);
        return URI.create(location).getPath();
    }
}
