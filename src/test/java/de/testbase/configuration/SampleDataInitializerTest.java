package de.testbase.configuration;

import de.testbase.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SampleDataInitializerTest {

    @Mock
    private PersonRepository personRepository;
    @InjectMocks
    private SampleDataInitializer sampleDataInitializer;

    @Test
    void sampleDataIsInsertedIntoEmptyDatabase() {
        when(personRepository.count()).thenReturn(0L);

        sampleDataInitializer.run(null);

        verify(personRepository).saveAll(anyIterable());
    }

    @Test
    void existingDataIsKept() {
        when(personRepository.count()).thenReturn(1L);

        sampleDataInitializer.run(null);

        verify(personRepository, never()).deleteAll();
        verify(personRepository, never()).saveAll(anyIterable());
    }
}
