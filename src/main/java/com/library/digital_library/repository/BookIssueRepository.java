package com.library.digital_library.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.library.digital_library.model.Book;
import com.library.digital_library.model.BookIssue;
import com.library.digital_library.model.Student;

@Repository
public interface BookIssueRepository extends JpaRepository<BookIssue, Long> {

    List<BookIssue> findByReturnedFalseOrderByIdAsc();

    boolean existsByBookAndStudentAndReturnedFalse(Book book, Student student);
}
