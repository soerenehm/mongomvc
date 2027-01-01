package de.testbase.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * An entry of the career, education or project list.
 *
 * @param start required, the lists are sorted by it
 * @param end   {@code null} if the entry is ongoing
 */
public record ProfileEntry(LocalDate start, LocalDate end, String title, String organization, String description) {

    public ProfileEntry {
        Objects.requireNonNull(start, "start must be set");
    }
}
