package com.sharath.studentmanagementsystem.repository;

import com.sharath.studentmanagementsystem.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByFirstNameContainingIgnoreCase(String keyword);

    List<Student> findByDepartmentIgnoreCase(String department);

    List<Student> findBySemester(Integer semester);
}