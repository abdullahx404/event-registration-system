package edu.university.eventreg.registration;

import edu.university.eventreg.record.RecordStore;
import edu.university.eventreg.record.RegistrationRecord;
import edu.university.eventreg.session.Session;
import edu.university.eventreg.session.SessionManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests covering valid registrations, duplicate rejection,
 * unknown sessions, and concurrent session capacity limits.
 */
class RegistrationServiceTest {

    @Test
    void allowsValidRegistration() {
        SessionManager sessions = new SessionManager();
        sessions.addSession(new Session("AI-101", "AI Workshop", 2));
        RecordStore store = new RecordStore();

        try (RegistrationService service = new RegistrationService(sessions, store, 2)) {
            RegistrationRecord result = service.submit("P01", "AI-101").join();

            assertTrue(result.confirmed());
            assertEquals("CONFIRMED", result.message());
            assertEquals(1, store.getConfirmedRecords().size());
        }
    }

    @Test
    void rejectsDuplicateRegistrationForSameSession() {
        SessionManager sessions = new SessionManager();
        sessions.addSession(new Session("AI-101", "AI Workshop", 3));
        RecordStore store = new RecordStore();

        try (RegistrationService service = new RegistrationService(sessions, store, 2)) {
            RegistrationRecord first = service.submit("P01", "AI-101").join();
            RegistrationRecord duplicate = service.submit("P01", "AI-101").join();

            assertTrue(first.confirmed());
            assertFalse(duplicate.confirmed());
            assertEquals("DUPLICATE", duplicate.message());
            assertEquals(1, sessions.getSession("AI-101").orElseThrow().getEnrolledCount());
        }
    }

    @Test
    void rejectsUnknownSession() {
        SessionManager sessions = new SessionManager();
        RecordStore store = new RecordStore();

        try (RegistrationService service = new RegistrationService(sessions, store, 2)) {
            RegistrationRecord result = service.submit("P01", "NO-SUCH-SESSION").join();

            assertFalse(result.confirmed());
            assertEquals("SESSION_NOT_FOUND", result.message());
        }
    }

    @Test
    void enforcesCapacityLimitUnderConcurrentRequests() {
        int capacity = 5;
        int totalParticipants = 25;
        SessionManager sessions = new SessionManager();
        Session cloud = new Session("CLOUD-202", "Cloud Lab", capacity);
        sessions.addSession(cloud);
        RecordStore store = new RecordStore();

        try (RegistrationService service = new RegistrationService(sessions, store, 6)) {
            List<CompletableFuture<RegistrationRecord>> futures = new ArrayList<>();
            for (int i = 1; i <= totalParticipants; i++) {
                futures.add(service.submit("P" + i, "CLOUD-202"));
            }

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            long confirmed = futures.stream().map(CompletableFuture::join).filter(RegistrationRecord::confirmed).count();
            long full = futures.stream().map(CompletableFuture::join)
                    .filter(r -> "SESSION_FULL".equals(r.message())).count();

            assertEquals(capacity, confirmed);
            assertEquals(totalParticipants - capacity, full);
            assertEquals(capacity, cloud.getEnrolledCount());
            assertEquals(0, cloud.getAvailableSeats());
        }
    }

    @Test
    void preventsDuplicateWhenSameParticipantSubmitsConcurrently() {
        SessionManager sessions = new SessionManager();
        Session ai = new Session("AI-101", "AI Workshop", 10);
        sessions.addSession(ai);
        RecordStore store = new RecordStore();

        try (RegistrationService service = new RegistrationService(sessions, store, 4)) {
            List<CompletableFuture<RegistrationRecord>> futures = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                futures.add(service.submit("P01", "AI-101"));
            }

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            long confirmed = futures.stream().map(CompletableFuture::join).filter(RegistrationRecord::confirmed).count();
            assertEquals(1, confirmed);
            assertEquals(1, ai.getEnrolledCount());
        }
    }
}
