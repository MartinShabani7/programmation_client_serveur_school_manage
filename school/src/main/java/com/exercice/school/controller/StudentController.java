package com.exercice.school.controller;

import com.exercice.school.dto.StudentDTO;
import com.exercice.school.entity.Student;
import com.exercice.school.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentRepository studentRepository;

    /**
     * Ajouter un nouvel étudiant
     */
    @PostMapping
    public ResponseEntity<StudentDTO> addStudent(@RequestBody StudentDTO studentDTO) {
        Student student = new Student(
            studentDTO.getNom(),
            studentDTO.getEmail(),
            studentDTO.getTelephone()
        );
        Student savedStudent = studentRepository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedStudent));
    }

    /**
     * Lister tous les étudiants
     */
    @GetMapping
    public ResponseEntity<List<StudentDTO>> getAllStudents() {
        List<StudentDTO> students = studentRepository.findAll()
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(students);
    }

    /**
     * Récupérer un étudiant par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable Long id) {
        return studentRepository.findById(id)
            .map(student -> ResponseEntity.ok(convertToDTO(student)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Modifier un étudiant
     */
    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentDTO studentDTO) {
        return studentRepository.findById(id)
            .map(student -> {
                student.setNom(studentDTO.getNom());
                student.setEmail(studentDTO.getEmail());
                student.setTelephone(studentDTO.getTelephone());
                Student updatedStudent = studentRepository.save(student);
                return ResponseEntity.ok(convertToDTO(updatedStudent));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Supprimer un étudiant
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Convertir une entité Student en DTO
     */
    private StudentDTO convertToDTO(Student student) {
        return new StudentDTO(
            student.getId(),
            student.getNom(),
            student.getEmail(),
            student.getTelephone()
        );
    }
}
