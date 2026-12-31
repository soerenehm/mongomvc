package de.testbase.repository;

import de.testbase.domain.Person;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.util.Optional;

public interface PersonRepository extends MongoRepository<Person, String> {

    Optional<Person> findByLastNameIgnoreCase(String lastName);

    @Query("{'lastName' : ?0, 'birthDate': {$gte: ?1, $lte: ?2}}")
    Optional<Person> findByLastNameAndBirthDateBetween(String lastName, LocalDate firstDay, LocalDate lastDay);
}
