package org.example.java_appication_project.repository;

import org.example.java_appication_project.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
