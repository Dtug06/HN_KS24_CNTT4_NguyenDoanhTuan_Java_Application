package org.example.java_appication_project.repository;

import org.example.java_appication_project.model.BorrowingDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowingDetailRepository extends JpaRepository<BorrowingDetail, Long> {
    List<BorrowingDetail> findByRecordId(Long recordId);
}
