package com.library.digital_library.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.library.digital_library.exception.BookNotFoundException;
import com.library.digital_library.exception.BookAlreadyReturnedException;
import com.library.digital_library.exception.BookIssueNotFoundException;
import com.library.digital_library.exception.DuplicateUSNException;
import com.library.digital_library.exception.InvalidDateException;
import com.library.digital_library.exception.LibraryApplicationException;
import com.library.digital_library.exception.LibraryRecordNotFoundException;
import com.library.digital_library.exception.NoAvailableCopiesException;
import com.library.digital_library.exception.StudentNotFoundException;

@ControllerAdvice(annotations = Controller.class)
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(LibraryApplicationException.class)
    public String handleLibraryException(
            LibraryApplicationException exception,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            RedirectAttributes redirectAttributes) {
        return handleFailure(
                titleFor(exception),
                exception.getMessage(),
                statusFor(exception),
                request,
                response,
                model,
                redirectAttributes);
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            MethodArgumentNotValidException.class,
            BindException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public String handleValidationException(
            Exception exception,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            RedirectAttributes redirectAttributes) {
        String message = validationMessage(exception);
        return handleFailure(
                "Invalid input",
                message,
                HttpStatus.BAD_REQUEST,
                request,
                response,
                model,
                redirectAttributes);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(
            IllegalArgumentException exception,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            RedirectAttributes redirectAttributes) {
        return handleFailure(
                "Invalid input",
                "One or more submitted values are invalid.",
                HttpStatus.BAD_REQUEST,
                request,
                response,
                model,
                redirectAttributes);
    }

    @ExceptionHandler(DataAccessException.class)
    public String handleDatabaseException(
            DataAccessException exception,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            RedirectAttributes redirectAttributes) {
        logger.error("Database operation failed for {}", request.getRequestURI(), exception);
        return handleFailure(
                "Database operation failed",
                "The request could not be completed because of a database error. Please try again.",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request,
                response,
                model,
                redirectAttributes);
    }

    @ExceptionHandler(Exception.class)
    public String handleUnexpectedException(
            Exception exception,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            RedirectAttributes redirectAttributes) {
        logger.error("Unexpected application error for {}", request.getRequestURI(), exception);
        return handleFailure(
                "Unexpected error",
                "An unexpected error occurred. Please try again later.",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request,
                response,
                model,
                redirectAttributes);
    }

    private String handleFailure(
            String title,
            String message,
            HttpStatus status,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            RedirectAttributes redirectAttributes) {
        String redirectTarget = redirectTarget(request);
        if (redirectTarget != null) {
            redirectAttributes.addFlashAttribute("error", message);
            return "redirect:" + redirectTarget;
        }

        response.setStatus(status.value());
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        model.addAttribute("statusCode", status.value());
        model.addAttribute("retryUrl", retryUrl(request));
        return "error";
    }

    private String redirectTarget(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return null;
        }

        String path = request.getRequestURI();
        if (path.startsWith("/books")) {
            return "/books";
        }
        if (path.startsWith("/students")) {
            return "/students";
        }
        if (path.startsWith("/records")) {
            return "/records";
        }
        if (path.startsWith("/issue-books")) {
            return "/issue-books";
        }
        if (path.startsWith("/return-books")) {
            return "/return-books";
        }
        if (path.startsWith("/calculate")) {
            return "/calculator";
        }
        return null;
    }

    private String retryUrl(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.startsWith("/books")) {
            return "/books";
        }
        if (path.startsWith("/students")) {
            return "/students";
        }
        if (path.startsWith("/records") || path.startsWith("/fine-receipt")) {
            return "/records";
        }
        if (path.startsWith("/issue-books")) {
            return "/issue-books";
        }
        if (path.startsWith("/return-books")) {
            return "/return-books";
        }
        return "/calculator";
    }

    private String titleFor(LibraryApplicationException exception) {
        if (exception instanceof InvalidDateException) {
            return "Invalid date";
        }
        if (exception instanceof BookNotFoundException
                || exception instanceof StudentNotFoundException
                || exception instanceof LibraryRecordNotFoundException
                || exception instanceof BookIssueNotFoundException) {
            return "Record not found";
        }
        if (exception instanceof NoAvailableCopiesException) {
            return "No available copies";
        }
        if (exception instanceof BookAlreadyReturnedException) {
            return "Book already returned";
        }
        if (exception instanceof DuplicateUSNException) {
            return "Duplicate student USN";
        }
        return "Request could not be completed";
    }

    private HttpStatus statusFor(LibraryApplicationException exception) {
        if (exception instanceof BookNotFoundException
                || exception instanceof StudentNotFoundException
                || exception instanceof LibraryRecordNotFoundException
                || exception instanceof BookIssueNotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        if (exception instanceof BookAlreadyReturnedException) {
            return HttpStatus.CONFLICT;
        }
        if (exception instanceof DuplicateUSNException) {
            return HttpStatus.CONFLICT;
        }
        return HttpStatus.BAD_REQUEST;
    }

    private String validationMessage(Exception exception) {
        if (exception instanceof ConstraintViolationException violationException) {
            return violationException.getConstraintViolations().stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .findFirst()
                    .orElse("Check the submitted values and try again.");
        }
        if (exception instanceof MethodArgumentNotValidException invalidException) {
            return invalidException.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .findFirst()
                    .orElse("Check the submitted values and try again.");
        }
        if (exception instanceof BindException bindException) {
            return bindException.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .findFirst()
                    .orElse("Check the submitted values and try again.");
        }
        if (exception instanceof MethodArgumentTypeMismatchException) {
            return "An ID or other typed value is invalid. Check the submitted value.";
        }
        return "A required value is missing or invalid. Check the form and try again.";
    }
}
