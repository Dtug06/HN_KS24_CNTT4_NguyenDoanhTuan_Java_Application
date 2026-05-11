package org.example.java_appication_project.service;

import jakarta.transaction.Transactional;
import org.example.java_appication_project.model.BorrowStatus;
import org.example.java_appication_project.model.BorrowingDetail;
import org.example.java_appication_project.model.BorrowingRecord;
import org.example.java_appication_project.model.Equipment;
import org.example.java_appication_project.repository.BorrowingDetailRepository;
import org.example.java_appication_project.repository.BorrowingRecordRepository;
import org.example.java_appication_project.repository.EquipmentRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {
    private final EquipmentRepository equipmentRepository;
    private final BorrowingRecordRepository recordRepository;
    private final BorrowingDetailRepository detailRepository;

    public AdminService(EquipmentRepository equipmentRepository, BorrowingRecordRepository recordRepository, BorrowingDetailRepository detailRepository) {
        this.equipmentRepository = equipmentRepository;
        this.recordRepository = recordRepository;
        this.detailRepository = detailRepository;
    }

    public List<Equipment> getEquipments() {
        return equipmentRepository.findAll();
    }

    public Equipment saveEquipment(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }

    public void deleteEquipment(Long equipmentId) {
        equipmentRepository.deleteById(equipmentId);
    }

    public Equipment updateEquipment(Long equipmentId, String name, String description, int quantity) {
        Equipment equipment = equipmentRepository.findById(equipmentId).orElseThrow();
        equipment.setName(name);
        equipment.setDescription(description);
        equipment.setQuantity(quantity);
        return equipmentRepository.save(equipment);
    }

    public List<BorrowingRecord> getPendingIssuingRecords() {
        return recordRepository.findByStatus(BorrowStatus.PENDING);
    }

    public Map<Long, String> getPendingRecordItemSummary() {
        List<BorrowingRecord> pendingRecords = getPendingIssuingRecords();
        Map<Long, String> summary = new LinkedHashMap<>();
        for (BorrowingRecord record : pendingRecords) {
            List<BorrowingDetail> details = detailRepository.findByRecordId(record.getId());
            if (details.isEmpty()) {
                summary.put(record.getId(), "Khong co chi tiet thiet bi");
                continue;
            }
            String itemText = details.stream()
                    .map(detail -> detail.getEquipment().getName() + " x" + detail.getQuantity())
                    .reduce((left, right) -> left + ", " + right)
                    .orElse("Khong co chi tiet thiet bi");
            summary.put(record.getId(), itemText);
        }
        return summary;
    }

    @Transactional
    public void issueRecord(Long recordId) {
        BorrowingRecord record = recordRepository.findById(recordId).orElseThrow();
        if (record.getStatus() != BorrowStatus.PENDING) {
            throw new IllegalArgumentException("Phieu muon khong o trang thai cho cap phat");
        }
        List<BorrowingDetail> details = detailRepository.findByRecordId(recordId);
        for (BorrowingDetail detail : details) {
            if (detail.getEquipment().getQuantity() < detail.getQuantity()) {
                throw new IllegalArgumentException("Thiet bi " + detail.getEquipment().getName() + " khong du ton kho");
            }
        }
        for (BorrowingDetail detail : details) {
            Equipment equipment = detail.getEquipment();
            equipment.setQuantity(equipment.getQuantity() - detail.getQuantity());
            equipmentRepository.save(equipment);
        }
        record.setStatus(BorrowStatus.APPROVED);
        recordRepository.save(record);
    }
}
