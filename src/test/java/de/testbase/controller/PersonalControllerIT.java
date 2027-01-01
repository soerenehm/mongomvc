package de.testbase.controller;

import com.mongodb.client.MongoCollection;
import de.testbase.TestcontainersConfiguration;
import de.testbase.configuration.SampleDataInitializer;
import de.testbase.domain.Person;
import de.testbase.repository.PersonRepository;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PersonalControllerIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private MongoTemplate mongoTemplate;
    @Autowired
    private SampleDataInitializer sampleDataInitializer;

    @Test
    void defaultPersonIsShown() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("1969")))
                .andExpect(content().string(containsString("Musterstadt")));
    }

    @Test
    void personIsFoundIgnoringCase() throws Exception {
        mockMvc.perform(get("/persoenlich/mustermann")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Max")));
    }

    @Test
    void unknownPersonIsNotFound() throws Exception {
        mockMvc.perform(get("/persoenlich/unknown")).andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("No person with lastname unknown found.")));
    }

    @Test
    void personIsFoundByBirthYear() throws Exception {
        mockMvc.perform(get("/persoenlich/ehm?year=1969")).andExpect(status().isOk())
                .andExpect(content().string(containsString("1969")));
    }

    @Test
    void personWithOtherBirthYearIsNotFound() throws Exception {
        mockMvc.perform(get("/persoenlich/Ehm?year=1970")).andExpect(status().isNotFound())
                .andExpect(view().name("error"));
    }

    @Test
    void birthYearIncludesFirstDayOfYear() throws Exception {
        mockMvc.perform(get("/persoenlich/Mustermann?year=1970")).andExpect(status().isOk());
    }

    @ParameterizedTest
    @CsvSource({
            "/beruf/Ehm, Berufserfahrung, 01/2009, heute, Softwarearchitekt, 04/1997, Softwareentwickler",
            "/ausbildung/Ehm, Ausbildung, 10/1991, 03/1997, Diplom-Informatiker, 08/1980, Abitur",
            "/projekte/Ehm, Projekte, 01/2020, 06/2022, Dokumentenarchiv, 03/2015, Kundenportal"})
    void entriesAreShownNewestFirst(String path, String title, String start, String end, String newest,
                                    String olderStart, String older) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder(
                        "<h3>" + title, start, end, newest, olderStart, older)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/beruf/Mustermann", "/ausbildung/Mustermann", "/projekte/Mustermann"})
    void emptyListIsShown(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Keine Einträge")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/beruf/unknown", "/ausbildung/unknown", "/projekte/unknown", "/druck/unknown"})
    void pagesOfUnknownPersonAreNotFound(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isNotFound()).andExpect(view().name("error"));
    }

    @Test
    void printPageShowsCompleteProfile() throws Exception {
        mockMvc.perform(get("/druck/Ehm")).andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("Persönliche Daten</h3>", "1969",
                        "<h3>Berufserfahrung", "<h3>Ausbildung", "<h3>Projekte")));
    }

    @ParameterizedTest
    @CsvSource({"/, Ehm", "/persoenlich/Mustermann, Mustermann", "/persoenlich/unknown, Ehm"})
    void menuLinksLeadToPagesOfShownPerson(String path, String lastName) throws Exception {
        String html = mockMvc.perform(get(path)).andReturn().getResponse().getContentAsString();
        String menu = html.substring(html.indexOf("<nav"), html.indexOf("</nav>"));
        List<String> links = Pattern.compile("href=\"([^\"]*)\"").matcher(menu).results()
                .map(match -> match.group(1)).toList();

        assertThat(links).containsExactly("/", "/persoenlich/" + lastName, "/beruf/" + lastName,
                "/ausbildung/" + lastName, "/projekte/" + lastName, "/druck/" + lastName);
        for (String link : links) {
            mockMvc.perform(get(link)).andExpect(status().isOk());
        }
    }

    @Test
    void personStoredWithoutListsIsShown() throws Exception {
        MongoCollection<Document> persons = mongoTemplate.getCollection("persons");
        Document stored = new Document("firstName", "Erna").append("lastName", "Altbestand");
        persons.insertOne(stored);
        try {
            mockMvc.perform(get("/druck/Altbestand")).andExpect(status().isOk())
                    .andExpect(content().string(containsString("Keine Einträge")));
        } finally {
            persons.deleteOne(new Document("_id", stored.getObjectId("_id")));
        }
    }

    @Test
    void apiDocsListPersonPaths() throws Exception {
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/persoenlich/{lastName}']").exists());
    }

    @Test
    void birthDateIsStoredAsUtcMidnight() {
        Document document = mongoTemplate.getCollection("persons").find(new Document("lastName", "Ehm")).first();

        assertThat(document.getDate("birthDate")).isEqualTo(Date.from(Instant.parse("1969-09-30T00:00:00Z")));
    }

    @Test
    void existingDataSurvivesRestart() {
        Person added = personRepository.save(
                new Person("Erika", "Beispiel", LocalDate.of(1980, 5, 5), "erika@example.com"));
        try {
            long count = personRepository.count();

            sampleDataInitializer.run(null);

            assertThat(personRepository.count()).isEqualTo(count);
            assertThat(personRepository.findById(added.getId())).isPresent();
        } finally {
            personRepository.delete(added);
        }
    }
}
