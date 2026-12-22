package de.htw_berlin.mininotion;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "*")
public class PageController {

    private final PageRepository pageRepository;

    public PageController(PageRepository pageRepository) {
        this.pageRepository = pageRepository;
    }

    @GetMapping
    public List<Page> getAllPages() {
        return pageRepository.findAll();
    }

    @PostMapping
    public Page createPage(@RequestBody Page page) {
        return pageRepository.save(page);
    }

    @DeleteMapping("/{id}")
    public void deletePage(@PathVariable Long id) {
        pageRepository.deleteById(id);
    }
}
