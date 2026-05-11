package org.example.java_appication_project.repository;

import org.example.java_appication_project.model.MentoringSession;
import org.example.java_appication_project.model.Status;
import org.example.java_appication_project.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface MentoringSessionRepository extends JpaRepository<MentoringSession, Long> {
    boolean existsByLecturerIdAndSessionDateAndSessionTimeAndStatusNot(
            Long lecturerId, LocalDate sessionDate, LocalTime sessionTime, Status excludedStatus
    );

    List<MentoringSession> findByStudentOrderBySessionDateDescSessionTimeDesc(User student);

    List<MentoringSession> findByLecturerIdAndStatus(Long lecturerId, Status status);

    long countByLecturerIdAndStatus(Long lecturerId, Status status);

    List<MentoringSession> findByLecturerIdOrderBySessionDateDescSessionTimeDesc(Long lecturerId);
}
