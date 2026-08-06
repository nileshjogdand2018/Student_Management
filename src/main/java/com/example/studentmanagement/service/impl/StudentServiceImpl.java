package com.example.studentmanagement.service.impl;

import com.example.studentmanagement.dto.StudentDto;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.DuplicateEmailException;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.repository.StudentRepository;
import com.example.studentmanagement.service.StudentService;
import com.example.studentmanagement.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;
    private final MapperUtil mapperUtil;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${app.default-photo}")
    private String defaultPhoto;

    @Override
    @Transactional
    public StudentDto createStudent(StudentDto studentDto, MultipartFile file) {
        if (studentRepository.findByEmail(studentDto.getEmail()).isPresent()) {
            throw new DuplicateEmailException("Email already exists: " + studentDto.getEmail());
        }

        Student student = mapperUtil.toEntity(studentDto);
        student.setPhotoPath(saveFile(file));
        Student saved = studentRepository.save(student);
        log.info("Student created: {}", saved.getEmail());
        return mapperUtil.toDto(saved);
    }

    @Override
    @Transactional
    public StudentDto updateStudent(Long id, StudentDto studentDto, MultipartFile file) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));

        if (studentRepository.findByEmail(studentDto.getEmail()).filter(student -> !Objects.equals(student.getId(), id)).isPresent()) {
            throw new DuplicateEmailException("Email already exists: " + studentDto.getEmail());
        }

        existing.setFirstName(studentDto.getFirstName());
        existing.setLastName(studentDto.getLastName());
        existing.setEmail(studentDto.getEmail());
        existing.setMobile(studentDto.getMobile());
        existing.setGender(studentDto.getGender());
        existing.setDateOfBirth(studentDto.getDateOfBirth());
        existing.setCourse(studentDto.getCourse());
        existing.setAddress(studentDto.getAddress());
        existing.setCity(studentDto.getCity());
        existing.setState(studentDto.getState());
        existing.setCountry(studentDto.getCountry());
        existing.setPinCode(studentDto.getPinCode());
        existing.setStatus(studentDto.getStatus());
        if (file != null && !file.isEmpty()) {
            existing.setPhotoPath(saveFile(file));
        }
        existing.setUpdatedDate(LocalDateTime.now());
        Student updated = studentRepository.save(existing);
        log.info("Student updated: {}", updated.getEmail());
        return mapperUtil.toDto(updated);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
        studentRepository.delete(student);
        log.info("Student deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDto getStudentById(Long id) {
        return studentRepository.findById(id)
                .map(mapperUtil::toDto)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDto> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable).map(mapperUtil::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDto> searchStudents(String name, String email, String course, String status, String city, Pageable pageable) {
        return studentRepository.searchStudents(name, email, course, status, city, pageable).map(mapperUtil::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDto> getRecentStudents() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdDate"));
        return studentRepository.findAll(pageable).getContent().stream().map(mapperUtil::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalStudents() {
        return studentRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getActiveStudents() {
        return studentRepository.countByStatus("ACTIVE");
    }

    @Override
    @Transactional(readOnly = true)
    public long getInactiveStudents() {
        return studentRepository.countByStatus("INACTIVE");
    }

    @Override
    @Transactional(readOnly = true)
    public long getCoursesCount() {
        return studentRepository.findAll().stream().map(Student::getCourse).distinct().count();
    }

    private String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("File size must be less than 5MB.");
        }

        try {
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);
            String originalName = Objects.requireNonNull(file.getOriginalFilename());
            String extension = originalName.substring(originalName.lastIndexOf('.'));
            String fileName = UUID.randomUUID() + extension;
            Path targetPath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to store uploaded file", e);
        }
    }
}
