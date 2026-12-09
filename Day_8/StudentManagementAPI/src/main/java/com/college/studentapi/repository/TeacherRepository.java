package com.college.studentapi.repository;

import com.college.studentapi.model.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Page<Teacher> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
