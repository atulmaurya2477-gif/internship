package com.college.studentapi.config;

import com.college.studentapi.model.Department;
import com.college.studentapi.model.Student;
import com.college.studentapi.model.Teacher;
import com.college.studentapi.repository.DepartmentRepository;
import com.college.studentapi.repository.StudentRepository;
import com.college.studentapi.repository.TeacherRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seed(DepartmentRepository departmentRepository,
                           StudentRepository studentRepository,
                           TeacherRepository teacherRepository) {
        return args -> {
            Department cse = new Department("CSE");
            Department it = new Department("IT");
            cse = departmentRepository.save(cse);
            it = departmentRepository.save(it);

            Student neha = new Student();
            neha.setName("Neha");
            neha.setEmail("neha@college.edu");
            neha.setCgpa(8.7);
            neha.setDepartment(cse);
            studentRepository.save(neha);

            Student ravi = new Student();
            ravi.setName("Ravi");
            ravi.setEmail("ravi@college.edu");
            ravi.setCgpa(8.2);
            ravi.setDepartment(it);
            studentRepository.save(ravi);

            Teacher teacher = new Teacher();
            teacher.setName("Anita Sharma");
            teacher.setEmail("anita@college.edu");
            teacher.setSpecialization("Java");
            teacherRepository.save(teacher);
        };
    }
}
