package com.exercice.school.controller;

import com.exercice.school.dto.CourseDTO;
import com.exercice.school.dto.EnrollmentDTO;
import com.exercice.school.dto.StudentDTO;
import com.exercice.school.entity.Course;
import com.exercice.school.entity.Enrollment;
import com.exercice.school.entity.Student;
import com.exercice.school.repository.CourseRepository;
import com.exercice.school.repository.EnrollmentRepository;
import com.exercice.school.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    /**
     * Inscrire un étudiant à un cours
     */
    @PostMapping
    public ResponseEntity<?> enrollStudentInCourse(@RequestBody EnrollmentDTO enrollmentDTO) {
        Student student = studentRepository.findById(enrollmentDTO.getStudentId())
            .orElse(null);
        Course course = courseRepository.findById(enrollmentDTO.getCourseId())
            .orElse(null);

        if (student == null || course == null) {
            return ResponseEntity.badRequest()
                .body("Étudiant ou cours introuvable");
        }

        // Vérifier si l'étudiant est déjà inscrit à ce cours
        if (enrollmentRepository.findByStudentAndCourse(student, course).isPresent()) {
            return ResponseEntity.badRequest()
                .body("L'étudiant est déjà inscrit à ce cours");
        }

        Enrollment enrollment = new Enrollment(
            student,
            course,
            enrollmentDTO.getDateInscription() != null ? 
                enrollmentDTO.getDateInscription() : LocalDate.now()
        );
        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(convertToDTO(savedEnrollment));
    }

    /**
     * Lister tous les cours auxquels un étudiant est inscrit
     */
    @GetMapping("/student/{studentId}/courses")
    public ResponseEntity<?> getStudentCourses(@PathVariable Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            return ResponseEntity.notFound().build();
        }

        List<CourseDTO> courses = enrollmentRepository.findCoursesByStudentId(studentId)
            .stream()
            .map(this::convertCourseToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    /**
     * Lister tous les étudiants inscrits dans un cours
     */
    @GetMapping("/course/{courseId}/students")
    public ResponseEntity<?> getCourseStudents(@PathVariable Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            return ResponseEntity.notFound().build();
        }

        List<StudentDTO> students = enrollmentRepository.findStudentsByCourseId(courseId)
            .stream()
            .map(this::convertStudentToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(students);
    }

    /**
     * Lister toutes les inscriptions
     */
    @GetMapping
    public ResponseEntity<List<EnrollmentDTO>> getAllEnrollments() {
        List<EnrollmentDTO> enrollments = enrollmentRepository.findAll()
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(enrollments);
    }

    /**
     * Récupérer une inscription par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentDTO> getEnrollmentById(@PathVariable Long id) {
        return enrollmentRepository.findById(id)
            .map(enrollment -> ResponseEntity.ok(convertToDTO(enrollment)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Supprimer une inscription
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        if (enrollmentRepository.existsById(id)) {
            enrollmentRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Supprimer l'inscription d'un étudiant à un cours
     */
    @DeleteMapping("/student/{studentId}/course/{courseId}")
    public ResponseEntity<?> removeStudentFromCourse(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        Student student = studentRepository.findById(studentId).orElse(null);
        Course course = courseRepository.findById(courseId).orElse(null);

        if (student == null || course == null) {
            return ResponseEntity.notFound().build();
        }

        Enrollment enrollment = enrollmentRepository.findByStudentAndCourse(student, course)
            .orElse(null);

        if (enrollment == null) {
            return ResponseEntity.notFound().build();
        }

        enrollmentRepository.delete(enrollment);
        return ResponseEntity.noContent().build();
    }

    /**
     * Convertir une entité Enrollment en DTO
     */
    private EnrollmentDTO convertToDTO(Enrollment enrollment) {
        return new EnrollmentDTO(
            enrollment.getId(),
            enrollment.getStudent().getId(),
            enrollment.getCourse().getId(),
            enrollment.getDateInscription()
        );
    }

    /**
     * Convertir une entité Course en DTO
     */
    private CourseDTO convertCourseToDTO(Course course) {
        return new CourseDTO(
            course.getId(),
            course.getTitre(),
            course.getDescription(),
            course.getProfesseur()
        );
    }

    /**
     * Convertir une entité Student en DTO
     */
    private StudentDTO convertStudentToDTO(Student student) {
        return new StudentDTO(
            student.getId(),
            student.getNom(),
            student.getEmail(),
            student.getTelephone()
        );
    }
}
