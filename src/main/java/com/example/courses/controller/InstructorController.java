package com.example.courses.controller;

import com.example.courses.dto.CourseResponse;
import com.example.courses.dto.InstructorRequest;
import com.example.courses.dto.InstructorResponse;
import com.example.courses.service.CourseService;
import com.example.courses.service.InstructorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/instructors")
public class InstructorController {

    private final InstructorService instructorService;
    private final CourseService courseService;

    public InstructorController(InstructorService instructorService, CourseService courseService) {
        this.instructorService = instructorService;
        this.courseService = courseService;
    }

    @GetMapping
    public List<InstructorResponse> getAll() {
        return instructorService.findAll();
    }

    @GetMapping("/{id}")
    public InstructorResponse getById(@PathVariable Long id) {
        return instructorService.findById(id);
    }

    @GetMapping("/{id}/courses")
    public List<CourseResponse> getCourses(@PathVariable Long id) {
        return courseService.findByInstructor(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstructorResponse create(@Valid @RequestBody InstructorRequest request) {
        return instructorService.create(request);
    }

    @PutMapping("/{id}")
    public InstructorResponse update(@PathVariable Long id, @Valid @RequestBody InstructorRequest request) {
        return instructorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        instructorService.delete(id);
    }
}
