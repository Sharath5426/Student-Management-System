package com.sharath.studentmanagementsystem.service.impl;

import com.sharath.studentmanagementsystem.dto.StudentDto;
import com.sharath.studentmanagementsystem.entity.Student;
import com.sharath.studentmanagementsystem.exception.StudentNotFoundException;
import com.sharath.studentmanagementsystem.repository.StudentRepository;
import com.sharath.studentmanagementsystem.service.StudentService;
import com.sharath.studentmanagementsystem.util.StudentMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger logger =
            LoggerFactory.getLogger(StudentServiceImpl.class);
    private static final Set<String> SORTABLE_PROPERTIES = Set.of(
            "id", "firstName", "lastName", "email", "department", "semester");

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public StudentDto saveStudent(StudentDto studentDto) {

        logger.info("Saving student with email: {}", studentDto.getEmail());

        Student student = StudentMapper.toEntity(studentDto);

        Student savedStudent = studentRepository.save(student);

        logger.info("Student saved successfully with ID: {}", savedStudent.getId());

        return StudentMapper.toDto(savedStudent);
    }

    @Override
    public List<StudentDto> getAllStudents() {

        logger.info("Fetching all students");

        return studentRepository.findAll()
                .stream()
                .map(StudentMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public StudentDto getStudentById(Long id) {

        logger.info("Fetching student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Student not found with ID: {}", id);
                    return new StudentNotFoundException("Student not found with ID: " + id);
                });

        return StudentMapper.toDto(student);
    }

    @Override
    public StudentDto updateStudent(Long id, StudentDto studentDto) {

        logger.info("Updating student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Student not found with ID: {}", id);
                    return new StudentNotFoundException("Student not found with ID: " + id);
                });

        student.setFirstName(studentDto.getFirstName());
        student.setLastName(studentDto.getLastName());
        student.setEmail(studentDto.getEmail());
        student.setPhoneNumber(studentDto.getPhoneNumber());
        student.setDepartment(studentDto.getDepartment());
        student.setSemester(studentDto.getSemester());

        Student updatedStudent = studentRepository.save(student);

        logger.info("Student updated successfully with ID: {}", updatedStudent.getId());

        return StudentMapper.toDto(updatedStudent);
    }

    @Override
    public void deleteStudent(Long id) {

        logger.info("Deleting student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(
                        "Student not found with ID: " + id));
        studentRepository.delete(student);

        logger.info("Student deleted successfully with ID: {}", id);
    }

    @Override
    public List<StudentDto> getStudents(int page,
                                        int size,
                                        String sortBy,
                                        String sortDir,
                                        String keyword,
                                        String department,
                                        Integer semester) {

        logger.info("Fetching students with pagination");

        if (page < 0) {
            throw new IllegalArgumentException("Page must be zero or greater.");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100.");
        }
        if (!SORTABLE_PROPERTIES.contains(sortBy)) {
            throw new IllegalArgumentException("Unsupported student sort field.");
        }
        if (!"asc".equalsIgnoreCase(sortDir) && !"desc".equalsIgnoreCase(sortDir)) {
            throw new IllegalArgumentException("Sort direction must be 'asc' or 'desc'.");
        }
        if (semester != null && (semester < 1 || semester > 8)) {
            throw new IllegalArgumentException("Semester must be between 1 and 8.");
        }

        Sort sort = "asc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        String normalizedKeyword = normalizeFilter(keyword);
        String normalizedDepartment = normalizeFilter(department);
        Page<Student> students = studentRepository.findFiltered(
                normalizedKeyword, normalizedDepartment, semester, pageable);

        return students.getContent()
                .stream()
                .map(StudentMapper::toDto)
                .toList();
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public List<StudentDto> searchByFirstName(String keyword) {

        logger.info("Searching students by first name: {}", keyword);

        return studentRepository.findByFirstNameContainingIgnoreCase(keyword)
                .stream()
                .map(StudentMapper::toDto)
                .toList();
    }

    @Override
    public List<StudentDto> searchByDepartment(String department) {

        logger.info("Searching students by department: {}", department);

        return studentRepository.findByDepartmentIgnoreCase(department)
                .stream()
                .map(StudentMapper::toDto)
                .toList();
    }

    @Override
    public List<StudentDto> searchBySemester(Integer semester) {

        logger.info("Searching students by semester: {}", semester);

        return studentRepository.findBySemester(semester)
                .stream()
                .map(StudentMapper::toDto)
                .toList();
    }
}