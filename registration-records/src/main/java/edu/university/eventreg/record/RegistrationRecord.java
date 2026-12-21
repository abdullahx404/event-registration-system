package edu.university.eventreg.record;

/**
 * Immutable outcome record for a single participant registration attempt.
 *
 * @param participantId unique participant identifier (e.g., "P01")
 * @param sessionId     conference session identifier (e.g., "AI-101")
 * @param confirmed     {@code true} if the seat was successfully booked
 * @param message       short explanation of the result (e.g., CONFIRMED, DUPLICATE, FULL)
 */
public record RegistrationRecord(
        String participantId,
        String sessionId,
        boolean confirmed,
        String message
) {
}
