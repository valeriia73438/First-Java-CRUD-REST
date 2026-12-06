package pl.edu.vistula.students;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;

@RestController
@RequestMapping(value = "/api/students", produces = "application/json")
public class StudentRestController {
    private final StudentService service;

    public StudentRestController(StudentService service) { this.service = service; }

    @GetMapping
    public List<Student> list(@RequestParam(required = false) String name) {
        return service.findByName(name);
    }

    @GetMapping("/statistics")
    public StudentStatistics statistics() {
        return new StudentStatistics(service.count(), "73952");
    }

    public record StudentStatistics(long totalStudents, String contributorStudentId) { }

    @GetMapping("/{id}")
    public Student get(@PathVariable Long id) { return service.findById(id); }

    @PostMapping(consumes = "application/json")
    public ResponseEntity<Student> create(@Valid @RequestBody Student input) {
        // Build a fresh entity so a client-supplied ID cannot overwrite a record.
        Student saved = service.save(new Student(input.getFirstName(), input.getLastName(),
            input.getEmail(), input.getCourse()));
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(saved.getId()).toUri()).body(saved);
    }

    @PutMapping(value = "/{id}", consumes = "application/json")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
