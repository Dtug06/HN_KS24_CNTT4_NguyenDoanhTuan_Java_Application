package org.example.java_appication_project.repository;

import org.example.java_appication_project.model.Lecturer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LecturerRepository extends JpaRepository<Lecturer, Long> {
    Optional<Lecturer> findByUserId(Long userId);
    List<Lecturer> findByDepartmentId(Long departmentId);
}
