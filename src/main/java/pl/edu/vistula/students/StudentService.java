package pl.edu.vistula.students;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Locale;
import org.springframework.validation.annotation.Validated;
import java.util.List;

@Service
@Validated
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> findAll() {
        return repository.findAll(Sort.by("lastName", "firstName", "id"));
    }

    public List<Student> findByName(String name) {
        if (name == null || name.isBlank()) return findAll();
        String query = name.toLowerCase(Locale.ROOT);
        return findAll().stream().filter(student ->
            student.getFirstName().toLowerCase(Locale.ROOT).contains(query)
            || student.getLastName().toLowerCase(Locale.ROOT).contains(query)).toList();
    }

    public long count() {
        return repository.count();
    }

    public Student findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    @Transactional
    public Student update(Long id, @Valid Student input) {
        Student student = findById(id);
        student.setFirstName(input.getFirstName());
        student.setLastName(input.getLastName());
        student.setEmail(input.getEmail());
        student.setCourse(input.getCourse());
        return repository.save(student);
    }

    @Transactional
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    public Student save(@Valid Student student) {
        return repository.save(student);
    }

    public void delete(Student student) {
        repository.deleteById(student.getId());
    }
}
