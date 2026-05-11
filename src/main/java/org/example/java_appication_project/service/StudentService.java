package org.example.java_appication_project.service;

import jakarta.transaction.Transactional;
import org.example.java_appication_project.dto.BookingRequest;
import org.example.java_appication_project.model.AcademicEvaluation;
import org.example.java_appication_project.model.BorrowingDetail;
import org.example.java_appication_project.model.BorrowingRecord;
import org.example.java_appication_project.model.Department;
import org.example.java_appication_project.model.Lecturer;
import org.example.java_appication_project.model.MentoringSession;
import org.example.java_appication_project.model.Status;
import org.example.java_appication_project.model.User;
import org.example.java_appication_project.repository.AcademicEvaluationRepository;
import org.example.java_appication_project.repository.BorrowingDetailRepository;
import org.example.java_appication_project.repository.BorrowingRecordRepository;
import org.example.java_appication_project.repository.DepartmentRepository;
import org.example.java_appication_project.repository.LecturerRepository;
import org.example.java_appication_project.repository.MentoringSessionRepository;
import org.example.java_appication_project.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentService {
    private final UserRepository userRepository;
    private final LecturerRepository lecturerRepository;
    private final DepartmentRepository departmentRepository;
    private final MentoringSessionRepository sessionRepository;
    private final BorrowingRecordRepository recordRepository;
    private final BorrowingDetailRepository detailRepository;
    private final AcademicEvaluationRepository evaluationRepository;
    public StudentService(UserRepository userRepository, LecturerRepository lecturerRepository, DepartmentRepository departmentRepository, MentoringSessionRepository sessionRepository, BorrowingRecordRepository recordRepository, BorrowingDetailRepository detailRepository, AcademicEvaluationRepository evaluationRepository) {
        this.userRepository = userRepository;
        this.lecturerRepository = lecturerRepository;
        this.departmentRepository = departmentRepository;
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.detailRepository = detailRepository;
        this.evaluationRepository = evaluationRepository;
    }

    public List<Lecturer> getAllLecturers() {
        return lecturerRepository.findAll();
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public void bookSession(Long studentId, BookingRequest request) {
        User student = userRepository.findById(studentId).orElseThrow();
        Lecturer lecturer = lecturerRepository.findById(request.lecturerId()).orElseThrow();
        if (lecturer.getDepartment() == null || !lecturer.getDepartment().getId().equals(request.departmentId())) {
            throw new IllegalArgumentException("Giang vien khong thuoc khoa/nganh da chon");
        }
        LocalDateTime target = LocalDateTime.of(request.sessionDate(), request.sessionTime());
        if (target.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Khong the dat lich trong qua khu");
        }
        boolean isBusy = sessionRepository.existsByLecturerIdAndSessionDateAndSessionTimeAndStatusNot(
                lecturer.getId(), request.sessionDate(), request.sessionTime(), Status.CANCELLED
        );
        if (isBusy) {
            throw new IllegalArgumentException("Khung gio da co nguoi dat");
        }
        MentoringSession session = new MentoringSession();
        session.setStudent(student);
        session.setLecturer(lecturer);
        session.setSessionDate(request.sessionDate());
        session.setSessionTime(request.sessionTime());
        session.setStatus(Status.PENDING);
        sessionRepository.save(session);
    }

    @Transactional
    public void cancelSession(Long studentId, Long sessionId) {
        MentoringSession session = sessionRepository.findById(sessionId).orElseThrow();
        if (!session.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("Ban khong duoc huy lich nay");
        }
        if (session.getStatus() != Status.PENDING) {
            throw new IllegalArgumentException("Chi duoc huy lich dang cho");
        }
        LocalDateTime sessionDateTime = LocalDateTime.of(session.getSessionDate(), session.getSessionTime());
        if (sessionDateTime.minusHours(24).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Chi duoc huy truoc 24 gio");
        }
        session.setStatus(Status.CANCELLED);
        sessionRepository.save(session);
    }

    public List<MentoringSession> getMySessions(Long studentId) {
        User student = userRepository.findById(studentId).orElseThrow();
        return sessionRepository.findByStudentOrderBySessionDateDescSessionTimeDesc(student);
    }

    public List<BorrowingRecord> getMyBorrowingRecords(Long studentId) {
        return recordRepository.findByStudentId(studentId);
    }

    public Map<Long, String> getEvaluationBySessionId(Long studentId) {
        List<AcademicEvaluation> evaluations = evaluationRepository.findBySessionStudentIdOrderBySessionSessionDateDescSessionSessionTimeDesc(studentId);
        Map<Long, String> result = new HashMap<>();
        for (AcademicEvaluation evaluation : evaluations) {
            if (evaluation.getSession() != null) {
                result.put(evaluation.getSession().getId(), evaluation.getEvaluation());
            }
        }
        return result;
    }

    /**
     * Chi tiết thiết bị theo phiên tư vấn (phiếu mượn) cho màn hồ sơ học tập.
     */
    public Map<Long, List<BorrowingDetail>> getBorrowingDetailsBySessionId(Long studentId) {
        List<BorrowingRecord> records = recordRepository.findByStudentId(studentId);
        Map<Long, List<BorrowingDetail>> map = new HashMap<>();
        for (BorrowingRecord record : records) {
            if (record.getSession() == null) {
                continue;
            }
            map.put(record.getSession().getId(), detailRepository.findByRecordId(record.getId()));
        }
        return map;
    }
}
