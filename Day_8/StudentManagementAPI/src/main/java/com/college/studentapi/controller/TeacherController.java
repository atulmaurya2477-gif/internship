package com.college.studentapi.controller;

import com.college.studentapi.model.Teacher;
import com.college.studentapi.repository.TeacherRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/teachers")
public class TeacherController {
    private final TeacherRepository repository;

    public TeacherController(TeacherRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Page<Teacher> search(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return repository.findByNameContainingIgnoreCase(name, pageable);
    }

    @GetMapping("/{id}")
    public Teacher one(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Teacher add(@RequestBody Teacher teacher) {
        teacher.setId(null);
        return repository.save(teacher);
    }

    @PutMapping("/{id}")
    public Teacher update(@PathVariable Long id, @RequestBody Teacher teacher) {
        Teacher existing = one(id);
        existing.setName(teacher.getName());
        existing.setEmail(teacher.getEmail());
        existing.setSpecialization(teacher.getSpecialization());
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repository.delete(one(id));
    }
}
