package io.github.anigaut.adhdresources.professional;

import io.github.anigaut.adhdresources.professional.dto.ProfessionalResponseDTO;
import io.github.anigaut.adhdresources.review.ReviewService;
import io.github.anigaut.adhdresources.review.dto.PublicReviewResponseDTO;
import lombok.RequiredArgsConstructor;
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
    public ResponseEntity<List<ProfessionalResponseDTO>> getProfessionals(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "false") boolean online) {
        return ResponseEntity.ok(professionalService.getProfessionals(type, state, city, online));
    }

    @GetMapping("/search-by-name")
    public ResponseEntity<List<ProfessionalResponseDTO>> getProfessionalsByName(@RequestParam String name) {
        return ResponseEntity.ok(professionalService.getProfessionalsByName(name));
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<PublicReviewResponseDTO>> getReviewsForProfessional(
            @PathVariable UUID id,
            Authentication authentication) {
        String callerEmail = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(reviewService.getReviewsByProfessionalId(id, callerEmail));
    }
}