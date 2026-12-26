package io.github.anigaut.adhdresources.professional;

import io.github.anigaut.adhdresources.professional.dto.ProfessionalResponseDTO;
import io.github.anigaut.adhdresources.review.ReviewService;
import io.github.anigaut.adhdresources.review.dto.PublicReviewResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/professional")
@RequiredArgsConstructor
public class ProfessionalController {
    private final ProfessionalService professionalService;
    private final ReviewService reviewService;

    @GetMapping("/")
    public ResponseEntity<PagedModel<ProfessionalResponseDTO>> getProfessionals(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "false") boolean online,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(professionalService.getProfessionals(type, state, city, online, page));
    }

    @GetMapping("/search-by-name")
    public ResponseEntity<PagedModel<ProfessionalResponseDTO>> getProfessionalsByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(professionalService.getProfessionalsByName(name, page));
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<PublicReviewResponseDTO>> getReviewsForProfessional(
            @PathVariable UUID id,
            Authentication authentication) {
        String callerEmail = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(reviewService.getReviewsByProfessionalId(id, callerEmail));
    }
}