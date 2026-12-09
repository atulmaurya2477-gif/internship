package com.college.studentapi.repository;

import com.college.studentapi.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {
    @EntityGraph(attributePaths = "department")
    @Query("""
            select s from Student s
            where (:department is null or s.department.name = :department)
              and (:search is null
                   or lower(s.name) like lower(concat('%', :search, '%'))
                   or lower(s.email) like lower(concat('%', :search, '%')))
            """)
    Page<Student> search(
            @Param("department") String department,
            @Param("search") String search,
            Pageable pageable);

    @EntityGraph(attributePaths = "department")
    @Query("select s from Student s where s.department.name = :department and s.cgpa > :cgpa")
    Page<Student> findByDepartmentAndCgpaGreaterThan(
            @Param("department") String department,
            @Param("cgpa") double cgpa,
            Pageable pageable);
}
