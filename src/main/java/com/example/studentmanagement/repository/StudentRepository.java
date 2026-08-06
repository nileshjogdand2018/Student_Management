package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmail(String email);

    List<Student> findByCourse(String course);

    List<Student> findByStatus(String status);

    List<Student> findByFirstNameContainingIgnoreCase(String firstName);

    @Query("SELECT s FROM Student s WHERE " +
            "(:name IS NULL OR LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:email IS NULL OR LOWER(s.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:course IS NULL OR LOWER(s.course) = LOWER(:course)) AND " +
            "(:status IS NULL OR LOWER(s.status) = LOWER(:status)) AND " +
            "(:city IS NULL OR LOWER(s.city) LIKE LOWER(CONCAT('%', :city, '%')))" )
    Page<Student> searchStudents(@Param("name") String name,
                                 @Param("email") String email,
                                 @Param("course") String course,
                                 @Param("status") String status,
                                 @Param("city") String city,
                                 Pageable pageable);

    long countByStatus(String status);

    long countByCourse(String course);
}
