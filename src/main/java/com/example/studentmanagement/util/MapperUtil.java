package com.example.studentmanagement.util;

import com.example.studentmanagement.dto.StudentDto;
import com.example.studentmanagement.dto.UserDto;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.entity.User;
import org.springframework.stereotype.Component;

@Component
public class MapperUtil {

    public StudentDto toDto(Student student) {
        if (student == null) {
            return null;
        }
        return StudentDto.builder()
                .id(student.getId())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .email(student.getEmail())
                .mobile(student.getMobile())
                .gender(student.getGender())
                .dateOfBirth(student.getDateOfBirth())
                .course(student.getCourse())
                .address(student.getAddress())
                .city(student.getCity())
                .state(student.getState())
                .country(student.getCountry())
                .pinCode(student.getPinCode())
                .status(student.getStatus())
                .photoPath(student.getPhotoPath())
                .createdDate(student.getCreatedDate())
                .updatedDate(student.getUpdatedDate())
                .build();
    }

    public Student toEntity(StudentDto dto) {
        if (dto == null) {
            return null;
        }
        return Student.builder()
                .id(dto.getId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .mobile(dto.getMobile())
                .gender(dto.getGender())
                .dateOfBirth(dto.getDateOfBirth())
                .course(dto.getCourse())
                .address(dto.getAddress())
                .city(dto.getCity())
                .state(dto.getState())
                .country(dto.getCountry())
                .pinCode(dto.getPinCode())
                .status(dto.getStatus())
                .photoPath(dto.getPhotoPath())
                .build();
    }

    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .password(null)
                .role(user.getRole())
                .enabled(user.isEnabled())
                .build();
    }

    public User toEntity(UserDto dto) {
        if (dto == null) {
            return null;
        }
        return User.builder()
                .id(dto.getId())
                .username(dto.getUsername())
                .password(dto.getPassword())
                .role(dto.getRole())
                .enabled(dto.isEnabled())
                .build();
    }
}
