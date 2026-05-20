package rikkei.edu.bkt.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rikkei.edu.bkt.model.entity.Student;
import rikkei.edu.bkt.repository.StudentRepository;

import java.util.*;

@RestController
@RequestMapping(value = "/api/students",produces = {"application/json", "application/xml"})
@RequiredArgsConstructor
public class StudentController {

    private final StudentRepository studentRepository;

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentOptional.get());
    }

    @PostMapping(consumes = {"application/json", "application/xml"})
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        student.setId(null);

        Student savedStudent = studentRepository.save(student);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
    }

    @PutMapping(value = "/{id}", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody Student request) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Student student = studentOptional.get();

        student.setFullName(request.getFullName());
        student.setEmail(request.getEmail());
        student.setGpa(request.getGpa());

        Student updatedStudent = studentRepository.save(student);

        return ResponseEntity.ok(updatedStudent);
    }

    @PatchMapping(value = "/{id}", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Student> patchStudent(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates
    ) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Student student = studentOptional.get();

        if (updates.containsKey("fullName")) {
            Object fullName = updates.get("fullName");
            if (fullName != null) {
                student.setFullName(fullName.toString());
            }
        }

        if (updates.containsKey("email")) {
            Object email = updates.get("email");
            if (email != null) {
                student.setEmail(email.toString());
            }
        }

        if (updates.containsKey("gpa")) {
            Object gpa = updates.get("gpa");
            if (gpa != null) {
                student.setGpa(Double.parseDouble(gpa.toString()));
            }
        }

        Student updatedStudent = studentRepository.save(student);

        return ResponseEntity.ok(updatedStudent);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        studentRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}