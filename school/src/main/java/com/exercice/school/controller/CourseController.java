package com.exercice.school.controller;

import com.exercice.school.dto.CourseDTO;
import com.exercice.school.entity.Course;
import com.exercice.school.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseRepository courseRepository;

    /**
     * Ajouter un nouveau cours
     */
    @PostMapping
    public ResponseEntity<CourseDTO> addCourse(@RequestBody CourseDTO courseDTO) {
        Course course = new Course(
            courseDTO.getTitre(),
            courseDTO.getDescription(),
            courseDTO.getProfesseur()
        );
        Course savedCourse = courseRepository.save(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedCourse));
    }

    /**
     * Lister tous les cours
     */
    @GetMapping
    public ResponseEntity<List<CourseDTO>> getAllCourses() {
        List<CourseDTO> courses = courseRepository.findAll()
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    /**
     * Récupérer un cours par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CourseDTO> getCourseById(@PathVariable Long id) {
        return courseRepository.findById(id)
            .map(course -> ResponseEntity.ok(convertToDTO(course)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Modifier un cours
     */
    @PutMapping("/{id}")
    public ResponseEntity<CourseDTO> updateCourse(
            @PathVariable Long id,
            @RequestBody CourseDTO courseDTO) {
        return courseRepository.findById(id)
            .map(course -> {
                course.setTitre(courseDTO.getTitre());
                course.setDescription(courseDTO.getDescription());
                course.setProfesseur(courseDTO.getProfesseur());
                Course updatedCourse = courseRepository.save(course);
                return ResponseEntity.ok(convertToDTO(updatedCourse));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Supprimer un cours
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        if (courseRepository.existsById(id)) {
            courseRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Convertir une entité Course en DTO
     */
    private CourseDTO convertToDTO(Course course) {
        return new CourseDTO(
            course.getId(),
            course.getTitre(),
            course.getDescription(),
            course.getProfesseur()
        );
    }
}
