package edu.university.eventreg.registration;

import edu.university.eventreg.record.RecordStore;
import edu.university.eventreg.record.RegistrationRecord;
import edu.university.eventreg.session.Session;
import edu.university.eventreg.session.SessionManager;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Minimal demonstration of concurrent participant registration processing.
 * Shows valid registrations, duplicate rejection, and capacity enforcement.
 */
public class Main {

    public static void main(String[] args) {
        SessionManager sessionManager = new SessionManager();
        sessionManager.addSession(new Session("AI-101", "AI & Machine Learning", 3));
        sessionManager.addSession(new Session("CLOUD-202", "Cloud Native Systems", 2));

        RecordStore recordStore = new RecordStore();

        try (RegistrationService service = new RegistrationService(sessionManager, recordStore, 4)) {
            // Submit 9 concurrent requests (includes a duplicate for P01 and overflow for both sessions)
            List<CompletableFuture<RegistrationRecord>> futures = List.of(
                    service.submit("P01", "AI-101"),
                    service.submit("P02", "AI-101"),
                    service.submit("P01", "AI-101"),     // duplicate
                    service.submit("P03", "AI-101"),
                    service.submit("P04", "AI-101"),     // exceeds capacity (3)
                    service.submit("P05", "CLOUD-202"),
                    service.submit("P06", "CLOUD-202"),
                    service.submit("P07", "CLOUD-202"),  // exceeds capacity (2)
                    service.submit("P08", "UNKNOWN-999") // missing session
            );

            // Wait asynchronously for all requests to complete
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            System.out.println("=== Registration Results ===");
            for (CompletableFuture<RegistrationRecord> future : futures) {
                RegistrationRecord r = future.join();
                System.out.printf("%-4s -> %-11s | %-9s | %s%n",
                        r.participantId(),
                        r.sessionId(),
                        r.confirmed() ? "CONFIRMED" : "REJECTED",
                        r.message());
            }

            System.out.println("\n=== Session Summary ===");
            for (Session s : sessionManager.getAllSessions()) {
                System.out.printf("%-11s (%s): %d/%d enrolled%n",
                        s.getId(), s.getTitle(), s.getEnrolledCount(), s.getCapacity());
            }
        }
    }
}
