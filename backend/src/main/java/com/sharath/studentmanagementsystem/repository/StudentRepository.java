package com.sharath.studentmanagementsystem.repository;

import com.sharath.studentmanagementsystem.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByFirstNameContainingIgnoreCase(String keyword);

    List<Student> findByDepartmentIgnoreCase(String department);

    List<Student> findBySemester(Integer semester);

    @Query("""
            SELECT student FROM Student student
            WHERE (:keyword IS NULL OR
                LOWER(student.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:department IS NULL OR
                LOWER(student.department) = LOWER(:department))
              AND (:semester IS NULL OR student.semester = :semester)
            """)
    Page<Student> findFiltered(
            @Param("keyword") String keyword,
            @Param("department") String department,
            @Param("semester") Integer semester,
            Pageable pageable);
}