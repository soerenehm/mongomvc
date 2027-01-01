package de.testbase.configuration;

import de.testbase.domain.Address;
import de.testbase.domain.Person;
import de.testbase.domain.ProfileEntry;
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
        ehm.addCareer(new ProfileEntry(LocalDate.of(1997, 4, 1), LocalDate.of(2008, 12, 31),
                "Softwareentwickler", "Beispiel GmbH, Musterstadt", "Entwicklung von Webanwendungen"));
        ehm.addCareer(new ProfileEntry(LocalDate.of(2009, 1, 1), null,
                "Softwarearchitekt", "Muster AG, Musterstadt", "Architektur von Java-Anwendungen"));
        ehm.addEducation(new ProfileEntry(LocalDate.of(1980, 8, 1), LocalDate.of(1989, 6, 30),
                "Abitur", "Gymnasium Musterstadt", "Schwerpunkt Mathematik und Physik"));
        ehm.addEducation(new ProfileEntry(LocalDate.of(1991, 10, 1), LocalDate.of(1997, 3, 31),
                "Diplom-Informatiker", "Universität Musterstadt", "Schwerpunkt Datenbanken"));
        ehm.addProject(new ProfileEntry(LocalDate.of(2015, 3, 1), LocalDate.of(2016, 9, 30),
                "Kundenportal", "Muster AG", "Portal mit Spring und Thymeleaf"));
        ehm.addProject(new ProfileEntry(LocalDate.of(2020, 1, 1), LocalDate.of(2022, 6, 30),
                "Dokumentenarchiv", "Muster AG", "Archiv auf Basis von MongoDB"));
        Person mustermann = new Person("Max", "Mustermann", LocalDate.of(1970, 1, 1), "max.mustermann@example.com");

        personRepository.saveAll(List.of(ehm, mustermann));
    }
}
