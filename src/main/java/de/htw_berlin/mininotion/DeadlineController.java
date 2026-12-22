package de.htw_berlin.mininotion;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/deadlines")
@CrossOrigin(origins = "*")
public class DeadlineController {

    private final DeadlineRepository repository;

    public DeadlineController(DeadlineRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Deadline> getAll() {
        return repository.findAllByOrderByDueDateAsc();
    }

    @PostMapping
    public Deadline create(@RequestBody Deadline deadline) {
        return repository.save(deadline);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}
