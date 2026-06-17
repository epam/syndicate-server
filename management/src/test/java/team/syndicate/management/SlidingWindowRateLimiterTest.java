/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package team.syndicate.management;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import team.syndicate.management.utils.SlidingWindowRateLimiter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlidingWindowRateLimiterTest {

    @Test
    void tryReserve_WhenTokensAvailable_ShouldSucceed() {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(14); // 14 permits per second

        // Act
        boolean result = rateLimiter.tryReserve(5);

        // Assert
        assertTrue(result, "Expected to successfully reserve 5 tokens when tokens are available.");
    }

    @Test
    void tryReserve_WhenRateLimitExceeded_ShouldFail() {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(14); // 14 permits per second
        rateLimiter.tryReserve(14); // Consume all tokens.

        // Act
        boolean result = rateLimiter.tryReserve(5);

        // Assert
        assertFalse(result, "Expected reservation to fail when rate limit is exceeded.");
    }

    @Test
    void tryReserve_WhenHighPermitCount_ShouldReserveFutureTokens() {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(14); // 14 permits per second

        // Act
        boolean result = rateLimiter.tryReserve(28);

        // Assert
        assertTrue(result, "Expected to reserve future tokens for a high recipient count.");
    }

    @Test
    void tryReserve_WhenZeroPermitCount_ShouldThrowException() {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(14); // 14 permits per second

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> rateLimiter.tryReserve(0),
                "Expected an IllegalArgumentException to be thrown for zero recipient count.");
    }

    @ParameterizedTest
    @CsvSource({
            "1, true",   // Single permit available
            "14, true",  // All permits available
            "50, true",  // Maximum allowed permits
    })
    void tryReserve_WithEdgeCases_ShouldBehaveAsExpected(int permits, boolean expectedResult) {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(14); // 14 permits per second

        // Act
        boolean result = rateLimiter.tryReserve(permits);

        // Assert
        assertEquals(expectedResult, result, "Unexpected result for permits: " + permits);
    }

    @Test
    void tryReserve_WhenExceedingMaxPermits_ShouldThrowException() {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(14); // 14 permits per second

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> rateLimiter.tryReserve(51),
                "Expected an IllegalArgumentException to be thrown for exceeding max permits.");
    }

    @Test
    void tryReserve_ConcurrentRequests_ShouldLimitReservations() throws InterruptedException {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(14); // 14 permits per second
        int threads = 10;
        Thread[] threadPool = new Thread[threads];
        boolean[] results = new boolean[threads];

        // Act
        for (int i = 0; i < threads; i++) {
            final int threadIndex = i;
            threadPool[i] = new Thread(() -> results[threadIndex] = rateLimiter.tryReserve(5));
            threadPool[i].start();
        }

        for (Thread thread : threadPool) {
            thread.join(1000); // Add timeout to prevent hanging
        }

        // Count successful reservations
        int successfulReservations = 0;
        for (boolean result : results) {
            if (result) {
                successfulReservations++;
            }
        }

        // Assert
        assertEquals(3, successfulReservations, "Expected 3 successful reservations due to rate limits.");
    }

    @Test
    void tryReserve_WhenFutureReservationActiveAndEnded_ShouldBehaveAsExpected() throws InterruptedException {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(10); // 10 permits per second

        // Act & Assert
        // Step 1: Reserve a large number of permits (e.g., 20)
        boolean initialReservation = rateLimiter.tryReserve(20);
        assertTrue(initialReservation, "Expected to successfully reserve 20 permits.");

        // Step 2: Try reserving more permits while the reservation is active
        boolean duringReservation = rateLimiter.tryReserve(5);
        assertFalse(duringReservation, "Expected reservation to fail while future permits are reserved.");

        // Step 3: Wait for the reservation to end (2 seconds for 20 permits + 0.5 second for calculation time loss)
        Thread.sleep(2500);

        // Step 4: Try reserving more permits after the reservation ends
        boolean afterReservation = rateLimiter.tryReserve(5);
        assertTrue(afterReservation, "Expected reservation to succeed after permits are replenished.");
    }

    @Test
    void tryReserve_WhenAtLeastOnePermitAvailable_ShouldReserveRemainingPermits() throws InterruptedException {
        // Arrange
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(10); // 10 permits per second

        // Step 1: Consume some permits to leave only 1 available
        boolean initialReservation = rateLimiter.tryReserve(9);
        assertTrue(initialReservation, "Expected to successfully reserve 9 permits.");

        // Step 2: Try reserving more permits (e.g., 5) when at least 1 permit is available
        boolean reservationWithOneAvailable = rateLimiter.tryReserve(5);
        assertTrue(reservationWithOneAvailable, "Expected to successfully reserve 5 permits when at least 1 is available.");

        // Step 3: Wait for the reservation to end (1 second for all used permits)
        Thread.sleep(1000);

        // Step 4: Verify that permits are replenished and can be reserved again
        boolean afterReplenishment = rateLimiter.tryReserve(6);
        assertTrue(afterReplenishment, "Expected to successfully reserve permits after replenishment.");
    }
}