package com.sharath.studentmanagementsystem.controller;

import com.sharath.studentmanagementsystem.dto.StudentDto;
import com.sharath.studentmanagementsystem.payload.ApiResponse;
import com.sharath.studentmanagementsystem.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StudentDto>> saveStudent(
            @Valid @RequestBody StudentDto studentDto) {

        StudentDto savedStudent = studentService.saveStudent(studentDto);

        ApiResponse<StudentDto> response =
                new ApiResponse<>(
                        true,
                        "Student created successfully",
                        savedStudent
                );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentDto>>> getAllStudents() {

        List<StudentDto> students = studentService.getAllStudents();

        ApiResponse<List<StudentDto>> response =
                new ApiResponse<>(
                        true,
                        "Students fetched successfully",
                        students
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDto>> getStudentById(
            @PathVariable Long id) {

        StudentDto student = studentService.getStudentById(id);

        ApiResponse<StudentDto> response =
                new ApiResponse<>(
                        true,
                        "Student found successfully",
                        student
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDto>> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentDto studentDto) {

        StudentDto updatedStudent = studentService.updateStudent(id, studentDto);

        ApiResponse<StudentDto> response =
                new ApiResponse<>(
                        true,
                        "Student updated successfully",
                        updatedStudent
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/page")
    public ResponseEntity<ApiResponse<List<StudentDto>>> getStudentsWithPagination(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "5") int size,

            @RequestParam(defaultValue = "id") String sortBy,

            @RequestParam(defaultValue = "asc") String sortDir,

            @RequestParam(required = false) String keyword,

            @RequestParam(required = false) String department,

            @RequestParam(required = false) Integer semester) {

        List<StudentDto> students =
                studentService.getStudents(
                        page, size, sortBy, sortDir, keyword, department, semester);

        ApiResponse<List<StudentDto>> response =
                new ApiResponse<>(
                        true,
                        "Students fetched successfully",
                        students
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<StudentDto>>> searchStudents(
            @RequestParam String keyword) {

        List<StudentDto> students =
                studentService.searchByFirstName(keyword);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Students found",
                        students
                )
        );
    }

    @GetMapping("/department")
    public ResponseEntity<ApiResponse<List<StudentDto>>> getByDepartment(
            @RequestParam String department) {

        List<StudentDto> students =
                studentService.searchByDepartment(department);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Department students",
                        students
                )
        );
    }

    @GetMapping("/semester")
    public ResponseEntity<ApiResponse<List<StudentDto>>> getBySemester(
            @RequestParam Integer semester) {

        List<StudentDto> students =
                studentService.searchBySemester(semester);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Semester students",
                        students
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteStudent(
            @PathVariable Long id) {

        studentService.deleteStudent(id);

        ApiResponse<String> response =
                new ApiResponse<>(
                        true,
                        "Student deleted successfully",
                        null
                );

        return ResponseEntity.ok(response);
    }
}