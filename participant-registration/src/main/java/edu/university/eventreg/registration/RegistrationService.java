package edu.university.eventreg.registration;

import edu.university.eventreg.record.RecordStore;
import edu.university.eventreg.record.RegistrationRecord;
import edu.university.eventreg.session.SessionManager;

import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Coordinates asynchronous participant registration using a Producer-Consumer architecture:
 * <ul>
 *   <li><b>Producer</b>: {@link #submit(String, String)} enqueues requests and returns a {@link CompletableFuture}.</li>
 *   <li><b>Consumers</b>: an {@link ExecutorService} thread pool drains the {@link BlockingQueue} concurrently.</li>
 *   <li><b>Thread safety</b>: relies on atomic duplicate tracking in {@link RecordStore}
 *       and a {@link java.util.concurrent.Semaphore} inside {@link edu.university.eventreg.session.Session}.</li>
 * </ul>
 */
public class RegistrationService implements AutoCloseable {

    // Special marker object placed on the queue to stop each consumer thread cleanly
    private static final RegistrationRequest POISON_PILL = new RegistrationRequest("__STOP__", "__STOP__", null);

    private final SessionManager sessionManager;
    private final RecordStore recordStore;
    private final BlockingQueue<RegistrationRequest> queue = new LinkedBlockingQueue<>();
    private final ExecutorService consumerPool;
    private final int workerCount;

    public RegistrationService(SessionManager sessionManager, RecordStore recordStore, int workerCount) {
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager must not be null");
        this.recordStore = Objects.requireNonNull(recordStore, "recordStore must not be null");
        if (workerCount <= 0) {
            throw new IllegalArgumentException("workerCount must be greater than zero");
        }
        this.workerCount = workerCount;
        this.consumerPool = Executors.newFixedThreadPool(workerCount);
        startConsumers();
    }

    /**
     * Starts background consumer worker threads that process queued requests.
     */
    private void startConsumers() {
        for (int i = 0; i < workerCount; i++) {
            consumerPool.submit(this::consumeLoop);
        }
    }

    /**
     * Producer API: submits a registration request without blocking the caller.
     *
     * @return a future completed once a consumer finishes processing the request
     */
    public CompletableFuture<RegistrationRecord> submit(String participantId, String sessionId) {
        Objects.requireNonNull(participantId, "participantId must not be null");
        Objects.requireNonNull(sessionId, "sessionId must not be null");

        CompletableFuture<RegistrationRecord> future = new CompletableFuture<>();
        queue.add(new RegistrationRequest(participantId, sessionId, future));
        return future;
    }

    /**
     * Consumer loop: waits for the next request, processes it, and exits on poison pill.
     */
    private void consumeLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                RegistrationRequest request = queue.take();
                if (request == POISON_PILL) {
                    return;
                }
                processAndComplete(request);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void processAndComplete(RegistrationRequest request) {
        try {
            RegistrationRecord result = process(request.participantId(), request.sessionId());
            recordStore.save(result);
            request.future().complete(result);
        } catch (RuntimeException ex) {
            request.future().completeExceptionally(ex);
        }
    }

    /**
     * Core registration workflow executed by consumer threads.
     * Order of checks prevents both duplicate seats and overbooking.
     */
    private RegistrationRecord process(String participantId, String sessionId) {
        // 1. Verify the requested session exists
        if (sessionManager.getSession(sessionId).isEmpty()) {
            return new RegistrationRecord(participantId, sessionId, false, "SESSION_NOT_FOUND");
        }

        // 2. Atomically guard against duplicate registration for the same (participant, session)
        if (!recordStore.tryMarkRegistered(participantId, sessionId)) {
            return new RegistrationRecord(participantId, sessionId, false, "DUPLICATE");
        }

        // 3. Reserve a seat via the session's Semaphore; roll back duplicate mark if full
        if (!sessionManager.tryReserveSeat(sessionId)) {
            recordStore.unmarkRegistered(participantId, sessionId);
            return new RegistrationRecord(participantId, sessionId, false, "SESSION_FULL");
        }

        return new RegistrationRecord(participantId, sessionId, true, "CONFIRMED");
    }

    /**
     * Sends one poison pill per worker and waits for all queued work to finish.
     */
    @Override
    public void close() {
        for (int i = 0; i < workerCount; i++) {
            queue.add(POISON_PILL);
        }
        consumerPool.shutdown();
        try {
            if (!consumerPool.awaitTermination(5, TimeUnit.SECONDS)) {
                consumerPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            consumerPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
