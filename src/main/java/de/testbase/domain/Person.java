package de.testbase.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.util.Assert;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter @Setter @NoArgsConstructor
@Document(collection = "persons")
public class Person {

    @Id
    private String id;

    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String eMail;
    private Set<Address> addresses = new HashSet<>();
    private List<ProfileEntry> career = new ArrayList<>();
    private List<ProfileEntry> education = new ArrayList<>();
    private List<ProfileEntry> projects = new ArrayList<>();

    public Person (String firstname, String lastname, LocalDate birthDate, String eMail) {
        this.firstName = firstname;
        this.lastName = lastname;
        this.birthDate = birthDate;
        this.eMail = eMail;
    }

    public void add(Address address) {
        Assert.notNull(address, "Adress must be filled");
        this.addresses.add(address);
    }

    public Set<Address> getAddresses() {
        return Collections.unmodifiableSet(addresses);
    }

    public void addCareer(ProfileEntry entry) {
        this.career.add(entry);
    }

    public void addEducation(ProfileEntry entry) {
        this.education.add(entry);
    }

    public void addProject(ProfileEntry entry) {
        this.projects.add(entry);
    }

    public List<ProfileEntry> getCareer() {
        return newestFirst(career);
    }

    public List<ProfileEntry> getEducation() {
        return newestFirst(education);
    }

    public List<ProfileEntry> getProjects() {
        return newestFirst(projects);
    }

    private static List<ProfileEntry> newestFirst(List<ProfileEntry> entries) {
        return entries.stream().sorted(Comparator.comparing(ProfileEntry::start).reversed()).toList();
    }
}
