package com.college.studentapi.controller;

import com.college.studentapi.model.Department;
import com.college.studentapi.repository.DepartmentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class DepartmentController {
    private final DepartmentRepository repository;

    public DepartmentController(DepartmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/departments")
    public List<Department> all() {
        return repository.findAll(Sort.by("name").ascending());
    }
}
