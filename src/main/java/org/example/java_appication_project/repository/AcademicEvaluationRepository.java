package org.example.java_appication_project.repository;

import org.example.java_appication_project.model.AcademicEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AcademicEvaluationRepository extends JpaRepository<AcademicEvaluation, Long> {
    List<AcademicEvaluation> findBySessionStudentIdOrderBySessionSessionDateDescSessionSessionTimeDesc(Long studentId);
}
