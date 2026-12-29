package io.github.anigaut.adhdresources.professional;

import io.github.anigaut.adhdresources.city.CityRepository;
import io.github.anigaut.adhdresources.core.exception.HttpException;
import io.github.anigaut.adhdresources.professionalType.ProfessionalType;
import io.github.anigaut.adhdresources.professionalType.ProfessionalTypeRepository;
import io.github.anigaut.adhdresources.state.State;
import io.github.anigaut.adhdresources.state.StateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

class ProfessionalServiceTest {
    private final ProfessionalRepository professionalRepository = mock(ProfessionalRepository.class);
    private final StateRepository stateRepository = mock(StateRepository.class);
    private final ProfessionalTypeRepository professionalTypeRepository = mock(ProfessionalTypeRepository.class);
    private final ProfessionalService professionalService = new ProfessionalService(
            professionalRepository, mock(ProfessionalMapper.class), mock(CityRepository.class),
            stateRepository, professionalTypeRepository);

    private static PageRequest pageRequest(int page) {
        return PageRequest.of(page, 12, Sort.by("name", "id"));
    }

    @BeforeEach
    void returnEmptyPages() {
        when(professionalRepository.search(any(), any(), any(), any(), anyBoolean(), any())).thenReturn(Page.empty());
    }

    @Test
    void searchWithoutFiltersIsRejected() {
        HttpException exception = assertThrows(HttpException.class,
                () -> professionalService.getProfessionals(null, null, null, null, false, 0));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(professionalRepository, never()).search(any(), any(), any(), any(), anyBoolean(), any());
    }

    @Test
    void unknownStateIsRejected() {
        when(stateRepository.findByName("Atlantis")).thenReturn(Optional.empty());

        HttpException exception = assertThrows(HttpException.class,
                () -> professionalService.getProfessionals(null, null, "Atlantis", null, false, 0));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(professionalRepository, never()).search(any(), any(), any(), any(), anyBoolean(), any());
    }

    @Test
    void validFiltersReachTheRepository() {
        when(professionalTypeRepository.findByTitle("Psychiatrist")).thenReturn(Optional.of(new ProfessionalType()));
        when(stateRepository.findByName("Kerala")).thenReturn(Optional.of(new State()));

        professionalService.getProfessionals(null, "Psychiatrist", null, null, false, 0);
        professionalService.getProfessionals(null, "Psychiatrist", "Kerala", null, false, 2);

        verify(professionalRepository).search(null, "Psychiatrist", null, null, false, pageRequest(0));
        verify(professionalRepository).search(null, "Psychiatrist", "Kerala", null, false, pageRequest(2));
    }

    @Test
    void onlineAloneReachesTheRepositoryAndNegativePageBecomesFirst() {
        professionalService.getProfessionals(null, null, null, null, true, -1);

        verify(professionalRepository).search(null, null, null, null, true, pageRequest(0));
    }

    @Test
    void nameAloneReachesTheRepositoryTrimmed() {
        professionalService.getProfessionals("  Sharma ", null, null, null, false, 0);

        verify(professionalRepository).search("Sharma", null, null, null, false, pageRequest(0));
    }

    @Test
    void blankNameAloneIsRejected() {
        HttpException exception = assertThrows(HttpException.class,
                () -> professionalService.getProfessionals("  ", null, null, null, false, 0));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }
}
