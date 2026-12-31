package de.testbase;

import de.testbase.configuration.SampleDataInitializer;
import de.testbase.domain.Person;
import de.testbase.repository.PersonRepository;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class MongoMockMvcIT {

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
        mockMvc.perform(get("/persoenlich/Ehm/filter?year=1969")).andExpect(status().isOk())
                .andExpect(content().string(containsString("1969")));
    }

    @Test
    void personWithOtherBirthYearIsNotFound() throws Exception {
        mockMvc.perform(get("/persoenlich/Ehm/filter?year=1970")).andExpect(status().isNotFound())
                .andExpect(view().name("error"));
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
