package org.example.java_appication_project.service;

import jakarta.transaction.Transactional;
import org.example.java_appication_project.dto.BorrowItemRequest;
import org.example.java_appication_project.dto.EvaluationRequest;
import org.example.java_appication_project.model.*;
import org.example.java_appication_project.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LecturerService {
    private final UserRepository userRepository;
    private final LecturerRepository lecturerRepository;
    private final MentoringSessionRepository sessionRepository;
    private final AcademicEvaluationRepository evaluationRepository;
    private final BorrowingRecordRepository recordRepository;
    private final BorrowingDetailRepository detailRepository;
    private final EquipmentRepository equipmentRepository;

    public LecturerService(UserRepository userRepository, LecturerRepository lecturerRepository, MentoringSessionRepository sessionRepository, AcademicEvaluationRepository evaluationRepository, BorrowingRecordRepository recordRepository, BorrowingDetailRepository detailRepository, EquipmentRepository equipmentRepository) {
        this.userRepository = userRepository;
        this.lecturerRepository = lecturerRepository;
        this.sessionRepository = sessionRepository;
        this.evaluationRepository = evaluationRepository;
        this.recordRepository = recordRepository;
        this.detailRepository = detailRepository;
        this.equipmentRepository = equipmentRepository;
    }

    public Lecturer findLecturerByUserId(Long userId) {
        userRepository.findById(userId).orElseThrow();
        return lecturerRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Tai khoan giang vien chua duoc khoi tao ho so"));
    }

    public List<MentoringSession> getPendingSessions(Long lecturerId) {
        return sessionRepository.findByLecturerIdAndStatus(lecturerId, Status.PENDING);
    }

    public List<Equipment> getEquipments() {
        return equipmentRepository.findAll();
    }

    public long countSessionsByStatus(Long lecturerId, Status status) {
        return sessionRepository.countByLecturerIdAndStatus(lecturerId, status);
    }

    /** Toàn bộ lịch của GV (hiển thị bảng tổng quan). */
    public List<MentoringSession> getAllSessionsForLecturer(Long lecturerId) {
        return sessionRepository.findByLecturerIdOrderBySessionDateDescSessionTimeDesc(lecturerId);
    }

    @Transactional
    public void completeSession(Long lecturerId, Long sessionId, EvaluationRequest request) {
        MentoringSession session = sessionRepository.findById(sessionId).orElseThrow();
        if (!session.getLecturer().getId().equals(lecturerId)) {
            throw new IllegalArgumentException("Khong dung giang vien phu trach");
        }
        if (session.getStatus() != Status.PENDING) {
            throw new IllegalArgumentException("Lich nay da duoc xu ly");
        }

        AcademicEvaluation evaluation = new AcademicEvaluation();
        evaluation.setSession(session);
        evaluation.setLecturer(session.getLecturer());
        evaluation.setEvaluation(request.evaluation());
        evaluationRepository.save(evaluation);

        BorrowingRecord record = new BorrowingRecord();
        record.setSession(session);
        record.setStudent(session.getStudent());
        record.setStatus(BorrowStatus.PENDING);
        recordRepository.save(record);

        for (BorrowItemRequest item : request.items()) {
            Equipment equipment = equipmentRepository.findById(item.equipmentId()).orElseThrow();
            BorrowingDetail detail = new BorrowingDetail();
            detail.setRecord(record);
            detail.setEquipment(equipment);
            detail.setQuantity(item.quantity());
            detailRepository.save(detail);
        }

        session.setStatus(Status.COMPLETED);
        sessionRepository.save(session);
    }
}
