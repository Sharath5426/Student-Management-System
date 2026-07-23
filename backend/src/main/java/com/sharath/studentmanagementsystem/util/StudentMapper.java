package com.sharath.studentmanagementsystem.util;

import com.sharath.studentmanagementsystem.dto.StudentDto;
import com.sharath.studentmanagementsystem.entity.Student;

public class StudentMapper {

    public static StudentDto toDto(Student student) {

        StudentDto dto = new StudentDto();

        dto.setId(student.getId());
        dto.setFirstName(student.getFirstName());
        dto.setLastName(student.getLastName());
        dto.setEmail(student.getEmail());
        dto.setPhoneNumber(student.getPhoneNumber());
        dto.setDepartment(student.getDepartment());
        dto.setSemester(student.getSemester());

        return dto;
    }

    public static Student toEntity(StudentDto dto) {

        Student student = new Student();

        student.setId(dto.getId());
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setEmail(dto.getEmail());
        student.setPhoneNumber(dto.getPhoneNumber());
        student.setDepartment(dto.getDepartment());
        student.setSemester(dto.getSemester());

        return student;
    }
}