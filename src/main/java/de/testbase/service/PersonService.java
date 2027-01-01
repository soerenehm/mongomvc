package de.testbase.service;

import de.testbase.domain.Person;
import de.testbase.repository.PersonRepository;
import org.springframework.data.domain.Range;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;

@Service
public class PersonService {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public Person getPersonByLastName(String lastName) {
        return personRepository.findByLastNameIgnoreCase(lastName)
                .orElseThrow(() -> new PersonNotFoundException(
                        "No person with lastname %s found.".formatted(lastName)));
    }

    public Person getPersonByLastNameAndBirthYear(String lastName, int birthYear) {
        LocalDate firstDay = LocalDate.of(birthYear, Month.JANUARY, 1);
        LocalDate lastDay = LocalDate.of(birthYear, Month.DECEMBER, 31);
        return personRepository.findByLastNameIgnoreCaseAndBirthDateBetween(lastName, Range.closed(firstDay, lastDay))
                .orElseThrow(() -> new PersonNotFoundException(
                        "No person with lastname %s and birth year %d found.".formatted(lastName, birthYear)));
    }
}
