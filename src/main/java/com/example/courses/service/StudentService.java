package com.example.courses.service;

import com.example.courses.dto.StudentRequest;
import com.example.courses.dto.StudentResponse;
import com.example.courses.exception.ConflictException;
import com.example.courses.exception.NotFoundException;
import com.example.courses.model.Student;
import com.example.courses.repository.EnrollmentRepository;
import com.example.courses.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;

    public StudentService(StudentRepository studentRepository, EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        // rule 4: student email must be unique
        if (studentRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("A student with email " + request.email() + " already exists");
        }
        Student student = new Student(request.name(), request.email());
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = getOrThrow(id);
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ConflictException("A student with email " + request.email() + " already exists");
        }
        student.setName(request.name());
        student.setEmail(request.email());
        return toResponse(student);
    }

    @Transactional
    public void delete(Long id) {
        Student student = getOrThrow(id);
        if (enrollmentRepository.existsByStudentId(id)) {
            throw new ConflictException("Cannot delete student " + id + ": he/she still has enrollments");
        }
        studentRepository.delete(student);
    }

    private Student getOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student", id));
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getEmail());
    }
}
