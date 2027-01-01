package de.testbase;

import de.testbase.configuration.SampleDataInitializer;
import de.testbase.domain.Person;
import de.testbase.domain.ProfileEntry;
import de.testbase.repository.PersonRepository;
import de.testbase.service.PersonNotFoundException;
import de.testbase.service.PersonService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Range;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MongoMockitoTests {

    @Mock
    private PersonRepository personRepository;
    @InjectMocks
    private PersonService personService;
    @InjectMocks
    private SampleDataInitializer sampleDataInitializer;

    private final Person person =
            new Person("Sören", "Ehm", LocalDate.of(1969, 9, 30), "soeren.ehm@example.com");

    @Test
    void personFoundByLastName() {
        when(personRepository.findByLastNameIgnoreCase("ehm")).thenReturn(Optional.of(person));

        assertThat(personService.getPersonByLastName("ehm")).isSameAs(person);
    }

    @Test
    void personNotFoundByLastNameThrowsException() {
        when(personRepository.findByLastNameIgnoreCase("unknown")).thenReturn(Optional.empty());

        assertThatExceptionOfType(PersonNotFoundException.class)
                .isThrownBy(() -> personService.getPersonByLastName("unknown"))
                .withMessage("No person with lastname unknown found.");
    }

    @Test
    void birthYearCoversWholeYear() {
        when(personRepository.findByLastNameIgnoreCaseAndBirthDateBetween(
                "Ehm", Range.closed(LocalDate.of(1969, 1, 1), LocalDate.of(1969, 12, 31))))
                .thenReturn(Optional.of(person));

        assertThat(personService.getPersonByLastNameAndBirthYear("Ehm", 1969)).isSameAs(person);
    }

    @Test
    void sampleDataIsInsertedIntoEmptyDatabase() {
        when(personRepository.count()).thenReturn(0L);

        sampleDataInitializer.run(null);

        verify(personRepository).saveAll(anyIterable());
    }

    @Test
    void existingDataIsKept() {
        when(personRepository.count()).thenReturn(1L);

        sampleDataInitializer.run(null);

        verify(personRepository, never()).deleteAll();
        verify(personRepository, never()).saveAll(anyIterable());
    }

    @Test
    void profileEntryNeedsStart() {
        assertThatNullPointerException()
                .isThrownBy(() -> new ProfileEntry(null, null, "Titel", "Firma", "Beschreibung"))
                .withMessage("start must be set");
    }
}
