package io.github.anigaut.adhdresources.staticPage;

import io.github.anigaut.adhdresources.staticPage.dto.StaticPageRequestDTO;
import io.github.anigaut.adhdresources.staticPage.dto.StaticPageResponseDTO;
import io.github.anigaut.adhdresources.staticPage.dto.StaticPageSummaryDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/static-page")
public class StaticPageController {
    private final StaticPageService staticPageService;

    @Autowired
    public StaticPageController(StaticPageService staticPageService) {
        this.staticPageService = staticPageService;
    }

    @GetMapping("/{slug}")
    public ResponseEntity<StaticPageResponseDTO> findStaticPageBySlug(@PathVariable String slug) {
        return ResponseEntity.status(HttpStatus.OK).body(staticPageService.findStaticPageBySlug(slug));
    }

    @PostMapping("/")
    public ResponseEntity<StaticPageResponseDTO> createStaticPage(@Valid @RequestBody StaticPageRequestDTO staticPageRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staticPageService.createStaticPage(staticPageRequestDTO));
    }

    @GetMapping("/")
    public ResponseEntity<List<StaticPageSummaryDTO>> getAllStaticPages() {
        return ResponseEntity.status(HttpStatus.OK).body(staticPageService.findAllStaticPages());
    }

    @GetMapping("/published")
    public ResponseEntity<PagedModel<StaticPageSummaryDTO>> getPublishedStaticPages(@RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.status(HttpStatus.OK).body(staticPageService.findPublishedStaticPages(page));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<StaticPageResponseDTO> updateStaticPage(@PathVariable UUID id, @Valid @RequestBody StaticPageRequestDTO staticPageRequestDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(staticPageService.updateStaticPage(id, staticPageRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStaticPage(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK).body(staticPageService.deleteStaticPage(id));
    }
}
