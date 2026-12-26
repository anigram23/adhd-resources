package io.github.anigaut.adhdresources.professional;

import io.github.anigaut.adhdresources.city.City;
import io.github.anigaut.adhdresources.city.CityRepository;
import io.github.anigaut.adhdresources.core.exception.HttpException;
import io.github.anigaut.adhdresources.core.utils.Constants;
import io.github.anigaut.adhdresources.professional.dto.ProfessionalRequestDTO;
import io.github.anigaut.adhdresources.professional.dto.ProfessionalResponseDTO;
import io.github.anigaut.adhdresources.professionalType.ProfessionalType;
import io.github.anigaut.adhdresources.professionalType.ProfessionalTypeRepository;
import io.github.anigaut.adhdresources.state.StateRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfessionalService {
    // id breaks ties between equal names, so no row repeats or goes missing across pages
    private static final Sort SORT = Sort.by("name", "id");

    private final ProfessionalRepository professionalRepository;
    private final ProfessionalMapper professionalMapper;
    private final CityRepository cityRepository;
    private final StateRepository stateRepository;
    private final ProfessionalTypeRepository professionalTypeRepository;

    public PagedModel<ProfessionalResponseDTO> getProfessionals(String type, String state, String city, boolean online, int page) {
        if (type == null && state == null && city == null && !online) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "Select a professional type, state, city or online consultations.");
        }

        if (type != null && professionalTypeRepository.findByTitle(type).isEmpty()) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "Professional type not found. Please try again.");
        }

        if (state != null && stateRepository.findByName(state).isEmpty()) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "State not found. Please try again.");
        }

        if (city != null && cityRepository.findByName(city).isEmpty()) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "City not found. Please try again.");
        }

        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Constants.PAGE_SIZE, SORT);
        return new PagedModel<>(
                professionalRepository.search(type, state, city, online, pageRequest).map(professionalMapper::toResponseDTO)
        );
    }

    public PagedModel<ProfessionalResponseDTO> getProfessionalsByName(String query, int page) {
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Constants.PAGE_SIZE, SORT);
        return new PagedModel<>(
                professionalRepository.findByNameContainingIgnoreCase(query, pageRequest).map(professionalMapper::toResponseDTO)
        );
    }

    private String generateSlug(String name, String type, String city) {
        String base = (name + "-" + type + "-" + city).toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (!professionalRepository.existsBySlug(base)) return base;
        int suffix = 2;
        while (professionalRepository.existsBySlug(base + "-" + suffix)) suffix++;
        return base + "-" + suffix;
    }

    @Transactional
    public Professional createProfessionalFromReview(ProfessionalRequestDTO professionalRequestDTO) {

        City city = cityRepository.findByName(professionalRequestDTO.getCityName())
                .orElseThrow(() -> new HttpException(HttpStatus.BAD_REQUEST, "cityName", "The City You Are Looking For Cannot be Found."));

        ProfessionalType professionalType = professionalTypeRepository.findByTitle(professionalRequestDTO.getProfessionalTypeTitle())
                .orElseThrow(() -> new HttpException(HttpStatus.BAD_REQUEST, "professionalTypeTitle", "The Professional Type You Are Looking For Cannot be Found."));

        Professional professional = professionalMapper.toEntity(professionalRequestDTO, city, professionalType);
        professional.setSlug(generateSlug(professionalRequestDTO.getName(), professionalType.getTitle(), city.getName()));
        return professionalRepository.save(professional);
    }
}
