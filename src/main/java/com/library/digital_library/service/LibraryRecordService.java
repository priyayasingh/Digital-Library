package com.library.digital_library.service;

import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.library.digital_library.exception.InvalidInputException;
import com.library.digital_library.exception.LibraryRecordNotFoundException;
import com.library.digital_library.model.LibraryRecord;
import com.library.digital_library.repository.LibraryRecordRepository;

@Service
public class LibraryRecordService {

    private static final Logger logger = LoggerFactory.getLogger(LibraryRecordService.class);

    private final LibraryRecordRepository repository;
    private final Validator validator;

    public LibraryRecordService(LibraryRecordRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    public LibraryRecord saveRecord(LibraryRecord record) throws InvalidInputException {
        if (record == null) {
            throw new InvalidInputException("A library record is required.");
        }

        Set<ConstraintViolation<LibraryRecord>> violations = validator.validate(record);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .findFirst()
                    .orElse("Library record information is invalid.");
            throw new InvalidInputException(message);
        }

        try {
            return repository.saveAndFlush(record);
        } finally {
            logger.debug("Finished attempting to save a library record.");
        }
    }

    public List<LibraryRecord> getAllRecords() {
        return repository.findAll();
    }

    public LibraryRecord getRecordById(Long id)
            throws InvalidInputException, LibraryRecordNotFoundException {
        validateId(id);
        return repository.findById(id)
                .orElseThrow(() -> new LibraryRecordNotFoundException(id));
    }

    public void deleteRecord(Long id) throws InvalidInputException, LibraryRecordNotFoundException {
        validateId(id);
        if (!repository.existsById(id)) {
            throw new LibraryRecordNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private void validateId(Long id) throws InvalidInputException {
        if (id == null || id <= 0) {
            throw new InvalidInputException("Library record ID must be a positive number.");
        }
    }
}