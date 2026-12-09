package com.library.digital_library.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void databaseFailureDoesNotExposeDatabaseDetails() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/test/database-error");
        MockHttpServletResponse response = new MockHttpServletResponse();
        ExtendedModelMap model = new ExtendedModelMap();

        String view = handler.handleDatabaseException(
                new DataIntegrityViolationException("sensitive SQL details"),
                request,
                response,
                model,
                new RedirectAttributesModelMap());

        assertEquals("error", view);
        assertEquals(500, response.getStatus());
        assertEquals(
                "The request could not be completed because of a database error. Please try again.",
                model.get("errorMessage"));
        assertFalse(model.get("errorMessage").toString().contains("sensitive SQL details"));
    }

    @Test
    void unexpectedFailureUsesSafeErrorMessage() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/test/unexpected-error");
        MockHttpServletResponse response = new MockHttpServletResponse();
        ExtendedModelMap model = new ExtendedModelMap();

        String view = handler.handleUnexpectedException(
                new IllegalStateException("private internal details"),
                request,
                response,
                model,
                new RedirectAttributesModelMap());

        assertEquals("error", view);
        assertEquals(500, response.getStatus());
        assertEquals(
                "An unexpected error occurred. Please try again later.",
                model.get("errorMessage"));
        assertFalse(model.get("errorMessage").toString().contains("private internal details"));
    }
}
