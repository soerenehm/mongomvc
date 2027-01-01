package de.testbase.service;

import de.testbase.domain.Person;
import de.testbase.repository.PersonRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;
    @InjectMocks
    private PersonService personService;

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
}
