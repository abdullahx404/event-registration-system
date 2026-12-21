package edu.university.eventreg.record;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for RecordStore covering duplicate detection and record storage.
 */
class RecordStoreTest {

    @Test
    void detectsDuplicateRegistrationForSameParticipantAndSession() {
        RecordStore store = new RecordStore();

        assertTrue(store.tryMarkRegistered("P01", "AI-101"));
        assertFalse(store.tryMarkRegistered("P01", "AI-101"));
        // Same participant can still register for a different session
        assertTrue(store.tryMarkRegistered("P01", "CLOUD-202"));
    }

    @Test
    void unmarkAllowsRetryWhenSeatReservationFails() {
        RecordStore store = new RecordStore();

        assertTrue(store.tryMarkRegistered("P02", "AI-101"));
        store.unmarkRegistered("P02", "AI-101");
        assertFalse(store.isRegistered("P02", "AI-101"));
        assertTrue(store.tryMarkRegistered("P02", "AI-101"));
    }

    @Test
    void savesAndFiltersConfirmedRecords() {
        RecordStore store = new RecordStore();
        store.save(new RegistrationRecord("P01", "AI-101", true, "CONFIRMED"));
        store.save(new RegistrationRecord("P01", "AI-101", false, "DUPLICATE"));

        assertEquals(2, store.getAllRecords().size());
        assertEquals(1, store.getConfirmedRecords().size());
    }
}
