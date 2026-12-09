package com.library.digital_library.controller;

import com.library.digital_library.exception.InvalidInputException;
import com.library.digital_library.exception.LibraryRecordNotFoundException;
import com.library.digital_library.service.LibraryRecordService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecordsController {

    private final LibraryRecordService libraryRecordService;

    public RecordsController(LibraryRecordService libraryRecordService) {
        this.libraryRecordService = libraryRecordService;
    }

    @GetMapping("/records")
    public String records(Model model) {

        model.addAttribute("records", libraryRecordService.getAllRecords());

        return "records";
    }

    @PostMapping("/records/delete/{id}")
    public String deleteRecord(@PathVariable Long id, RedirectAttributes redirectAttributes)
            throws InvalidInputException, LibraryRecordNotFoundException {
        libraryRecordService.deleteRecord(id);
        redirectAttributes.addFlashAttribute("success", "Library record deleted successfully.");
        return "redirect:/records";
    }
}