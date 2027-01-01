package de.testbase.repository;

import de.testbase.domain.Person;
import org.springframework.data.domain.Range;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface PersonRepository extends MongoRepository<Person, String> {

    Optional<Person> findByLastNameIgnoreCase(String lastName);

    Optional<Person> findByLastNameIgnoreCaseAndBirthDateBetween(String lastName, Range<LocalDate> birthDates);
}
