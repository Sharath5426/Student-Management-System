package com.sharath.studentmanagementsystem.service;

import com.sharath.studentmanagementsystem.dto.StudentDto;

import java.util.List;

public interface StudentService {

    StudentDto saveStudent(StudentDto studentDto);

    List<StudentDto> getAllStudents();

    StudentDto getStudentById(Long id);

    StudentDto updateStudent(Long id, StudentDto studentDto);

    void deleteStudent(Long id);

    List<StudentDto> getStudents(
            int page,
            int size,
            String sortBy,
            String sortDir,
            String keyword,
            String department,
            Integer semester);

    List<StudentDto> searchByFirstName(String keyword);

    List<StudentDto> searchByDepartment(String department);

    List<StudentDto> searchBySemester(Integer semester);
}