package org.example.java_appication_project.repository;

import org.example.java_appication_project.model.BorrowStatus;
import org.example.java_appication_project.model.BorrowingRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {
    List<BorrowingRecord> findByStatus(BorrowStatus status);
    List<BorrowingRecord> findByStudentId(Long studentId);
}
