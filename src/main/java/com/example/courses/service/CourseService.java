package com.example.courses.service;

import com.example.courses.dto.CourseRequest;
import com.example.courses.dto.CourseResponse;
import com.example.courses.exception.ConflictException;
import com.example.courses.exception.NotFoundException;
import com.example.courses.model.Course;
import com.example.courses.model.Instructor;
import com.example.courses.repository.CourseRepository;
import com.example.courses.repository.EnrollmentRepository;
import com.example.courses.repository.InstructorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private static final int MAX_COURSES_PER_INSTRUCTOR = 5;

    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseService(CourseRepository courseRepository,
                         InstructorRepository instructorRepository,
                         EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return courseRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findByInstructor(Long instructorId) {
        if (!instructorRepository.existsById(instructorId)) {
            throw new NotFoundException("Instructor", instructorId);
        }
        return courseRepository.findByInstructorId(instructorId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        Instructor instructor = getInstructorOrThrow(request.instructorId());
        checkInstructorLimit(instructor.getId());
        Course course = new Course(request.title(), request.hours(), request.price(), instructor);
        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = getOrThrow(id);
        Instructor instructor = getInstructorOrThrow(request.instructorId());
        // the limit only matters if the course moves to a different instructor
        if (!instructor.getId().equals(course.getInstructor().getId())) {
            checkInstructorLimit(instructor.getId());
        }
        course.setTitle(request.title());
        course.setHours(request.hours());
        course.setPrice(request.price());
        course.setInstructor(instructor);
        return toResponse(course);
    }

    @Transactional
    public void delete(Long id) {
        Course course = getOrThrow(id);
        if (enrollmentRepository.existsByCourseId(id)) {
            throw new ConflictException("Cannot delete course " + id + ": students are enrolled in it");
        }
        courseRepository.delete(course);
    }

    // rule 3: an instructor can't have more than 5 courses
    private void checkInstructorLimit(Long instructorId) {
        if (courseRepository.countByInstructorId(instructorId) >= MAX_COURSES_PER_INSTRUCTOR) {
            throw new ConflictException("Instructor " + instructorId + " already has "
                    + MAX_COURSES_PER_INSTRUCTOR + " courses, which is the maximum");
        }
    }

    private Course getOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course", id));
    }

    private Instructor getInstructorOrThrow(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Instructor", id));
    }

    private CourseResponse toResponse(Course c) {
        long enrolled = enrollmentRepository.countByCourseId(c.getId());
        return new CourseResponse(c.getId(), c.getTitle(), c.getHours(), c.getPrice(),
                c.getInstructor().getId(), c.getInstructor().getName(), enrolled);
    }
}
