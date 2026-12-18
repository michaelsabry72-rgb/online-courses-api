package com.example.courses.service;

import com.example.courses.dto.InstructorRequest;
import com.example.courses.dto.InstructorResponse;
import com.example.courses.exception.ConflictException;
import com.example.courses.exception.NotFoundException;
import com.example.courses.model.Instructor;
import com.example.courses.repository.CourseRepository;
import com.example.courses.repository.InstructorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InstructorService {

    private final InstructorRepository instructorRepository;
    private final CourseRepository courseRepository;

    public InstructorService(InstructorRepository instructorRepository, CourseRepository courseRepository) {
        this.instructorRepository = instructorRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public List<InstructorResponse> findAll() {
        return instructorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InstructorResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public InstructorResponse create(InstructorRequest request) {
        Instructor instructor = new Instructor(request.name(), request.email());
        return toResponse(instructorRepository.save(instructor));
    }

    @Transactional
    public InstructorResponse update(Long id, InstructorRequest request) {
        Instructor instructor = getOrThrow(id);
        instructor.setName(request.name());
        instructor.setEmail(request.email());
        return toResponse(instructor);
    }

    @Transactional
    public void delete(Long id) {
        Instructor instructor = getOrThrow(id);
        if (courseRepository.existsByInstructorId(id)) {
            throw new ConflictException("Cannot delete instructor " + id + ": he/she still has courses");
        }
        instructorRepository.delete(instructor);
    }

    private Instructor getOrThrow(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Instructor", id));
    }

    private InstructorResponse toResponse(Instructor i) {
        return new InstructorResponse(i.getId(), i.getName(), i.getEmail());
    }
}
