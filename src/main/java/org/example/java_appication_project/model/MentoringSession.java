package org.example.java_appication_project.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "mentoring_sessions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_lecturer_date_time",
                columnNames = {"lecturer_id", "session_date", "session_time"}
        )
)
@Getter
@Setter
public class MentoringSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne
    @JoinColumn(name = "lecturer_id")
    private Lecturer lecturer;

    @Column(name = "session_date")
    private java.time.LocalDate sessionDate;
    @Column(name = "session_time")
    private java.time.LocalTime sessionTime;

    @Enumerated(EnumType.STRING)
    private Status status;
}
