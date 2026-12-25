package io.github.anigaut.adhdresources.professional;

import io.github.anigaut.adhdresources.city.CityRepository;
import io.github.anigaut.adhdresources.core.exception.HttpException;
import io.github.anigaut.adhdresources.professionalType.ProfessionalType;
import io.github.anigaut.adhdresources.professionalType.ProfessionalTypeRepository;
import io.github.anigaut.adhdresources.state.State;
import io.github.anigaut.adhdresources.state.StateRepository;
import org.junit.jupiter.api.Test;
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

    @Test
    void searchWithoutFiltersIsRejected() {
        HttpException exception = assertThrows(HttpException.class,
                () -> professionalService.getProfessionals(null, null, null, false));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(professionalRepository, never()).search(any(), any(), any(), anyBoolean());
    }

    @Test
    void unknownStateIsRejected() {
        when(stateRepository.findByName("Atlantis")).thenReturn(Optional.empty());

        HttpException exception = assertThrows(HttpException.class,
                () -> professionalService.getProfessionals(null, "Atlantis", null, false));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(professionalRepository, never()).search(any(), any(), any(), anyBoolean());
    }

    @Test
    void validFiltersReachTheRepository() {
        when(professionalTypeRepository.findByTitle("Psychiatrist")).thenReturn(Optional.of(new ProfessionalType()));
        when(stateRepository.findByName("Kerala")).thenReturn(Optional.of(new State()));

        professionalService.getProfessionals("Psychiatrist", null, null, false);
        professionalService.getProfessionals("Psychiatrist", "Kerala", null, false);

        verify(professionalRepository).search("Psychiatrist", null, null, false);
        verify(professionalRepository).search("Psychiatrist", "Kerala", null, false);
    }

    @Test
    void onlineAloneReachesTheRepository() {
        professionalService.getProfessionals(null, null, null, true);

        verify(professionalRepository).search(null, null, null, true);
    }
}
