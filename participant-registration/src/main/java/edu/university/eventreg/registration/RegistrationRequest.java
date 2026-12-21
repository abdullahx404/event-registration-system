package edu.university.eventreg.registration;

import edu.university.eventreg.record.RegistrationRecord;

import java.util.concurrent.CompletableFuture;

/**
 * Work item placed on the Producer-Consumer queue.
 * Holds the caller's {@link CompletableFuture} so the consumer can deliver the result asynchronously.
 */
public record RegistrationRequest(
        String participantId,
        String sessionId,
        CompletableFuture<RegistrationRecord> future
) {
}
