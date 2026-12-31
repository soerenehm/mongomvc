package de.testbase.configuration;

import de.testbase.domain.Address;
import de.testbase.domain.Person;
import de.testbase.repository.PersonRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Fills an empty database with sample persons. Existing data is never touched.
 */
@Component
public class SampleDataInitializer implements ApplicationRunner {

    private final PersonRepository personRepository;

    public SampleDataInitializer(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (personRepository.count() > 0) {
            return;
        }

        Person ehm = new Person("Sören", "Ehm", LocalDate.of(1969, 9, 30), "soeren.ehm@example.com");
        ehm.add(new Address("Musterstraße 1", "12345", "Musterstadt"));
        Person mustermann = new Person("Max", "Mustermann", LocalDate.of(1970, 1, 1), "max.mustermann@example.com");

        personRepository.saveAll(List.of(ehm, mustermann));
    }
}
