package de.testbase.controller;

import de.testbase.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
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
    public String personal(Model model) {
        return personalByLastName(DEFAULT_LAST_NAME, model);
    }

    @Operation(summary = "Shows the person with the given last name")
    @GetMapping({"/{lastName}", "/persoenlich/{lastName}"})
    public String personalByLastName(@PathVariable String lastName, Model model) {
        model.addAttribute("person", personService.getPersonByLastName(lastName));
        return "persoenlich";
    }

    @Operation(summary = "Shows the person with the given last name and birth year")
    @GetMapping("/persoenlich/{lastName}/filter")
    public String personalByLastNameAndBirthYear(@PathVariable String lastName, @RequestParam int year, Model model) {
        model.addAttribute("person", personService.getPersonByLastNameAndBirthYear(lastName, year));
        return "persoenlich";
    }
}
