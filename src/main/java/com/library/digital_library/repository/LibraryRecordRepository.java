package com.library.digital_library.repository;

import com.library.digital_library.model.LibraryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LibraryRecordRepository extends JpaRepository<LibraryRecord, Long> {

}