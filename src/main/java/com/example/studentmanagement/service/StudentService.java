package com.example.studentmanagement.service;

import com.example.studentmanagement.dto.StudentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface StudentService {
    StudentDto createStudent(StudentDto studentDto, MultipartFile file);
    StudentDto updateStudent(Long id, StudentDto studentDto, MultipartFile file);
    void deleteStudent(Long id);
    StudentDto getStudentById(Long id);
    Page<StudentDto> getAllStudents(Pageable pageable);
    Page<StudentDto> searchStudents(String name, String email, String course, String status, String city, Pageable pageable);
    List<StudentDto> getRecentStudents();
    long getTotalStudents();
    long getActiveStudents();
    long getInactiveStudents();
    long getCoursesCount();
}
