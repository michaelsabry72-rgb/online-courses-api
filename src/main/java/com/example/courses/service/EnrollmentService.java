package com.example.courses.service;

import com.example.courses.dto.EnrollmentRequest;
import com.example.courses.dto.EnrollmentResponse;
import com.example.courses.dto.ProgressRequest;
import com.example.courses.exception.ConflictException;
import com.example.courses.exception.NotFoundException;
import com.example.courses.model.Course;
import com.example.courses.model.Enrollment;
import com.example.courses.model.Student;
import com.example.courses.repository.CourseRepository;
import com.example.courses.repository.EnrollmentRepository;
import com.example.courses.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             CourseRepository courseRepository,
                             StudentRepository studentRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findAll() {
        return enrollmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new NotFoundException("Student", studentId);
        }
        return enrollmentRepository.findByStudentId(studentId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public EnrollmentResponse create(EnrollmentRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course", request.courseId()));
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student", request.studentId()));

        // rule 1: same student can't enroll in the same course twice
        if (enrollmentRepository.existsByCourseIdAndStudentId(course.getId(), student.getId())) {
            throw new ConflictException("Student " + student.getId()
                    + " is already enrolled in course " + course.getId());
        }

        // a new enrollment always starts at 0 progress, dated today
        Enrollment enrollment = new Enrollment(course, student, LocalDate.now(), 0);
        return toResponse(enrollmentRepository.save(enrollment));
    }

    @Transactional
    public EnrollmentResponse updateProgress(Long id, ProgressRequest request) {
        Enrollment enrollment = getOrThrow(id);
        // rule 2: progress never goes backwards
        if (request.progress() < enrollment.getProgress()) {
            throw new ConflictException("Progress cannot go backwards: current is "
                    + enrollment.getProgress() + "%, requested " + request.progress() + "%");
        }
        enrollment.setProgress(request.progress());
        return toResponse(enrollment);
    }

    @Transactional
    public void delete(Long id) {
        enrollmentRepository.delete(getOrThrow(id));
    }

    private Enrollment getOrThrow(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Enrollment", id));
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        return new EnrollmentResponse(e.getId(),
                e.getCourse().getId(), e.getCourse().getTitle(),
                e.getStudent().getId(), e.getStudent().getName(),
                e.getEnrolledOn(), e.getProgress());
    }
}
