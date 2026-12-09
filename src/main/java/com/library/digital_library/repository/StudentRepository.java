package com.library.digital_library.repository;

import com.library.digital_library.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByUsnIgnoreCase(String usn);
}