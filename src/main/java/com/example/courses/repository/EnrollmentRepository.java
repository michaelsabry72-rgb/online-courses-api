package com.example.courses.repository;

import com.example.courses.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    long countByCourseId(Long courseId);

    boolean existsByCourseId(Long courseId);

    boolean existsByStudentId(Long studentId);

    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);

    List<Enrollment> findByStudentId(Long studentId);
}
