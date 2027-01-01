package de.testbase.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ProfileEntryTest {

    @Test
    void profileEntryNeedsStart() {
        assertThatNullPointerException()
                .isThrownBy(() -> new ProfileEntry(null, null, "Titel", "Firma", "Beschreibung"))
                .withMessage("start must be set");
    }
}
