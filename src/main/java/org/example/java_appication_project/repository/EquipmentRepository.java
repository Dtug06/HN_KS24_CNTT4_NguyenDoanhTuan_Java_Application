package org.example.java_appication_project.repository;

import org.example.java_appication_project.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
}
