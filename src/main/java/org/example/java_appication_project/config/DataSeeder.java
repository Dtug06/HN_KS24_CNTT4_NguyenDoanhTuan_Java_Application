//package org.example.java_appication_project.config;
//
//import org.example.java_appication_project.model.*;
//import org.example.java_appication_project.repository.DepartmentRepository;
//import org.example.java_appication_project.repository.EquipmentRepository;
//import org.example.java_appication_project.repository.LabRoomTypeRepository;
//import org.example.java_appication_project.repository.LecturerRepository;
//import org.example.java_appication_project.repository.UserRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.stereotype.Component;
//
//import java.util.Optional;
//
//@Component
//public class DataSeeder implements CommandLineRunner {
//    private final DepartmentRepository departmentRepository;
//    private final UserRepository userRepository;
//    private final LecturerRepository lecturerRepository;
//    private final EquipmentRepository equipmentRepository;
//    private final LabRoomTypeRepository labRoomTypeRepository;
//    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//
//    public DataSeeder(DepartmentRepository departmentRepository, UserRepository userRepository, LecturerRepository lecturerRepository, EquipmentRepository equipmentRepository, LabRoomTypeRepository labRoomTypeRepository) {
//        this.departmentRepository = departmentRepository;
//        this.userRepository = userRepository;
//        this.lecturerRepository = lecturerRepository;
//        this.equipmentRepository = equipmentRepository;
//        this.labRoomTypeRepository = labRoomTypeRepository;
//    }
//
//    @Override
//    public void run(String... args) {
//        if (departmentRepository.count() == 0) {
//            Department d1 = new Department();
//            d1.setName("Cong nghe thong tin");
//            Department d2 = new Department();
//            d2.setName("Ky thuat phan mem");
//            departmentRepository.save(d1);
//            departmentRepository.save(d2);
//        }
//
//        if (labRoomTypeRepository.count() == 0) {
//            LabRoomType roomType1 = new LabRoomType();
//            roomType1.setName("Lab Phan mem");
//            LabRoomType roomType2 = new LabRoomType();
//            roomType2.setName("Lab Mang may tinh");
//            labRoomTypeRepository.save(roomType1);
//            labRoomTypeRepository.save(roomType2);
//        }
//
//        upsertUser("admin", Role.ADMIN, "System Admin", "admin@local");
//        User lecturerUser = upsertUser("lecturer1", Role.LECTURER, "Nguyen Van Mentor", "lecturer1@local");
//        upsertLecturerProfile(lecturerUser);
//
//        if (equipmentRepository.count() == 0) {
//            Equipment e1 = new Equipment();
//            e1.setName("Laptop Lab");
//            e1.setDescription("Laptop cho buoi thuc hanh");
//            e1.setQuantity(20);
//            Equipment e2 = new Equipment();
//            e2.setName("Tai lieu Java");
//            e2.setDescription("Tai lieu huong dan thuc hanh Java");
//            e2.setQuantity(100);
//            equipmentRepository.save(e1);
//            equipmentRepository.save(e2);
//        }
//    }
//
//    private User upsertUser(String username, Role role, String fullName, String email) {
//        Optional<User> existing = userRepository.findByUsername(username);
//        User user = existing.orElseGet(User::new);
//        user.setUsername(username);
//        user.setRole(role);
//        user.setFullName(fullName);
//        user.setEmail(email);
//        user.setPassword(encoder.encode("123456"));
//        return userRepository.save(user);
//    }
//
//    private void upsertLecturerProfile(User lecturerUser) {
//        if (departmentRepository.findAll().isEmpty()) {
//            return;
//        }
//        if (lecturerRepository.findByUserId(lecturerUser.getId()).isPresent()) {
//            return;
//        }
//        Lecturer lecturer = new Lecturer();
//        lecturer.setUser(lecturerUser);
//        lecturer.setDepartment(departmentRepository.findAll().get(0));
//        lecturer.setSpecialization("Java Web");
//        lecturerRepository.save(lecturer);
//    }
//}

package org.example.java_appication_project.config;

import org.example.java_appication_project.model.*;
import org.example.java_appication_project.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final LecturerRepository lecturerRepository;
    private final EquipmentRepository equipmentRepository;
    private final LabRoomTypeRepository labRoomTypeRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataSeeder(
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            LecturerRepository lecturerRepository,
            EquipmentRepository equipmentRepository,
            LabRoomTypeRepository labRoomTypeRepository
    ) {
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.lecturerRepository = lecturerRepository;
        this.equipmentRepository = equipmentRepository;
        this.labRoomTypeRepository = labRoomTypeRepository;
    }

    @Override
    public void run(String... args) {

        seedDepartments();
        seedLabRoomTypes();
        seedUsers();
        seedLecturers();
        seedEquipments();

        System.out.println("=== DATA SEEDED SUCCESSFULLY ===");
    }

    // =========================
    // DEPARTMENTS
    // =========================
    private void seedDepartments() {

        if (departmentRepository.count() > 0) {
            return;
        }

        List<String> departments = List.of(
                "Cong nghe thong tin",
                "Ky thuat phan mem",
                "Tri tue nhan tao",
                "An toan thong tin",
                "Mang may tinh",
                "Thiet ke do hoa",
                "Thuong mai dien tu",
                "Tai chinh ngan hang",
                "Ngon ngu Anh",
                "Co dien tu"
        );

        for (String name : departments) {
            Department department = new Department();
            department.setName(name);
            departmentRepository.save(department);
        }
    }

    // =========================
    // LAB ROOM TYPES
    // =========================
    private void seedLabRoomTypes() {

        if (labRoomTypeRepository.count() > 0) {
            return;
        }

        List<String> roomTypes = List.of(
                "Lab Phan mem",
                "Lab Mang may tinh",
                "Lab AI",
                "Lab IoT",
                "Lab An toan thong tin",
                "Lab Multimedia",
                "Lab Co khi",
                "Lab Thiet ke",
                "Lab Mobile",
                "Lab Embedded"
        );

        for (String name : roomTypes) {
            LabRoomType roomType = new LabRoomType();
            roomType.setName(name);
            labRoomTypeRepository.save(roomType);
        }
    }

    // =========================
    // USERS
    // =========================
    private void seedUsers() {

        upsertUser("admin", Role.ADMIN,
                "System Admin",
                "admin@local");

        upsertUser("student1", Role.STUDENT,
                "Nguyen Van A",
                "student1@local");

        upsertUser("student2", Role.STUDENT,
                "Tran Thi B",
                "student2@local");

        upsertUser("student3", Role.STUDENT,
                "Le Van C",
                "student3@local");

        upsertUser("student4", Role.STUDENT,
                "Pham Thi D",
                "student4@local");

        upsertUser("student5", Role.STUDENT,
                "Hoang Van E",
                "student5@local");

        upsertUser("lecturer1", Role.LECTURER,
                "Nguyen Van Mentor",
                "lecturer1@local");

        upsertUser("lecturer2", Role.LECTURER,
                "Tran Minh Duc",
                "lecturer2@local");

        upsertUser("lecturer3", Role.LECTURER,
                "Le Hoang Anh",
                "lecturer3@local");

        upsertUser("lecturer4", Role.LECTURER,
                "Pham Gia Bao",
                "lecturer4@local");
    }

    // =========================
    // LECTURERS
    // =========================
    private void seedLecturers() {

        List<User> lecturers = userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == Role.LECTURER)
                .toList();

        List<Department> departments = departmentRepository.findAll();

        if (departments.isEmpty()) {
            return;
        }

        int index = 0;

        for (User user : lecturers) {

            if (lecturerRepository.findByUserId(user.getId()).isPresent()) {
                continue;
            }

            Lecturer lecturer = new Lecturer();

            lecturer.setUser(user);

            lecturer.setDepartment(
                    departments.get(index % departments.size())
            );

            lecturer.setSpecialization(
                    switch (index) {
                        case 0 -> "Java Web";
                        case 1 -> "Spring Boot";
                        case 2 -> "Cyber Security";
                        default -> "Artificial Intelligence";
                    }
            );

            lecturerRepository.save(lecturer);

            index++;
        }
    }

    // =========================
    // EQUIPMENTS
    // =========================
    private void seedEquipments() {

        if (equipmentRepository.count() > 0) {
            return;
        }

        Equipment e1 = new Equipment();
        e1.setName("Laptop Dell");
        e1.setDescription("Laptop cho lap trinh");
        e1.setQuantity(20);

        Equipment e2 = new Equipment();
        e2.setName("May chieu Epson");
        e2.setDescription("Projector full HD");
        e2.setQuantity(10);

        Equipment e3 = new Equipment();
        e3.setName("Arduino Kit");
        e3.setDescription("Bo kit Arduino hoc IoT");
        e3.setQuantity(30);

        Equipment e4 = new Equipment();
        e4.setName("Raspberry Pi");
        e4.setDescription("May tinh mini");
        e4.setQuantity(15);

        Equipment e5 = new Equipment();
        e5.setName("Camera Sony");
        e5.setDescription("Camera quay video");
        e5.setQuantity(5);

        Equipment e6 = new Equipment();
        e6.setName("Microphone JBL");
        e6.setDescription("Micro khong day");
        e6.setQuantity(12);

        Equipment e7 = new Equipment();
        e7.setName("VR Headset");
        e7.setDescription("Kinh thuc te ao");
        e7.setQuantity(6);

        Equipment e8 = new Equipment();
        e8.setName("3D Printer");
        e8.setDescription("May in 3D");
        e8.setQuantity(2);

        Equipment e9 = new Equipment();
        e9.setName("Graphic Tablet");
        e9.setDescription("Bang ve dien tu");
        e9.setQuantity(8);

        Equipment e10 = new Equipment();
        e10.setName("Cisco Router");
        e10.setDescription("Router hoc mang");
        e10.setQuantity(10);

        equipmentRepository.saveAll(List.of(
                e1, e2, e3, e4, e5,
                e6, e7, e8, e9, e10
        ));
    }

    // =========================
    // UPSERT USER
    // =========================
    private User upsertUser(
            String username,
            Role role,
            String fullName,
            String email
    ) {

        Optional<User> existing = userRepository.findByUsername(username);

        User user = existing.orElseGet(User::new);

        user.setUsername(username);
        user.setRole(role);
        user.setFullName(fullName);
        user.setEmail(email);

        // password = 123456
        user.setPassword(
                encoder.encode("123456")
        );

        return userRepository.save(user);
    }
}