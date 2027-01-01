package de.testbase.controller;

import de.testbase.domain.Person;
import de.testbase.domain.ProfileEntry;
import de.testbase.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * The model attribute "currentPage" names the menu item to highlight.
 * springdoc only lists methods of a view controller that carry {@link Operation}.
 */
@Controller
public class PersonalController {

    private static final String DEFAULT_LAST_NAME = "Ehm";

    private final PersonService personService;

    public PersonalController(PersonService personService) {
        this.personService = personService;
    }

    @Operation(summary = "Shows the default person")
    @GetMapping("/")
    public String home(Model model) {
        return page("persoenlich", "home", personService.getPersonByLastName(DEFAULT_LAST_NAME), model);
    }

    @Operation(summary = "Shows the person with the given last name and, optionally, birth year")
    @GetMapping("/persoenlich/{lastName}")
    public String personal(@PathVariable String lastName, @RequestParam(required = false) Integer year, Model model) {
        Person person = year == null
                ? personService.getPersonByLastName(lastName)
                : personService.getPersonByLastNameAndBirthYear(lastName, year);
        return page("persoenlich", "persoenlich", person, model);
    }

    @Operation(summary = "Shows the career of a person")
    @GetMapping("/beruf/{lastName}")
    public String career(@PathVariable String lastName, Model model) {
        Person person = personService.getPersonByLastName(lastName);
        return entriesPage("beruf", "Berufserfahrung", person, person.getCareer(), model);
    }

    @Operation(summary = "Shows the education of a person")
    @GetMapping("/ausbildung/{lastName}")
    public String education(@PathVariable String lastName, Model model) {
        Person person = personService.getPersonByLastName(lastName);
        return entriesPage("ausbildung", "Ausbildung", person, person.getEducation(), model);
    }

    @Operation(summary = "Shows the projects of a person")
    @GetMapping("/projekte/{lastName}")
    public String projects(@PathVariable String lastName, Model model) {
        Person person = personService.getPersonByLastName(lastName);
        return entriesPage("projekte", "Projekte", person, person.getProjects(), model);
    }

    @Operation(summary = "Shows the complete profile of a person on one printable page")
    @GetMapping("/druck/{lastName}")
    public String print(@PathVariable String lastName, Model model) {
        return page("druck", "druck", personService.getPersonByLastName(lastName), model);
    }

    private static String entriesPage(String currentPage, String title, Person person, List<ProfileEntry> entries,
                                      Model model) {
        model.addAttribute("title", title);
        model.addAttribute("entries", entries);
        return page("eintraege", currentPage, person, model);
    }

    private static String page(String view, String currentPage, Person person, Model model) {
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("person", person);
        return view;
    }
}
