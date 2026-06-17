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

package team.syndicate.core.utils;

import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * @author Serhii Akhmetshin
 * Created: 05/05/2025
 */
public class RetryUtils {
    private static final int  DEFAULT_MAX_ATTEMPTS   = 5;
    private static final long DEFAULT_INITIAL_DELAY  = 500;   // 0.5 s
    private static final long DEFAULT_MAX_DELAY      = 8_000; // 8 s max

    private RetryUtils() {
        throw new RuntimeException("Class cant be instantiated");
    }

    public static <T> T withRetry(Callable<T> task) {
        return withRetry(task,
                DEFAULT_MAX_ATTEMPTS,
                DEFAULT_INITIAL_DELAY,
                DEFAULT_MAX_DELAY);
    }

    public static <T> T withRetry(Callable<T> task,
                                  int maxAttempts,
                                  long initialDelayMs,
                                  long maxDelayMs) {

        int  attempt = 1;
        long delay   = initialDelayMs;

        while (true) {
            try {
                return task.call();
            } catch (Exception ex) {
                if (attempt >= maxAttempts) {
                    throw new RuntimeException("Operation failed after " + attempt + " attempt(s)", ex);
                }
                sleepWithJitter(delay, maxDelayMs);
                delay = Math.min(delay * 2, maxDelayMs);
                attempt++;
            }
        }
    }

    // ThreadLocalRandom is intentionally used here: jitter for retry back-off is not a security-sensitive operation
    // and does not require cryptographic randomness.
    @SuppressWarnings("java:S2245")
    private static void sleepWithJitter(long delay, long cap) {
        long jitter = ThreadLocalRandom.current().nextLong(100, 500); // 100–500 ms
        long sleep  = Math.min(delay, cap) + jitter;

        try {
            TimeUnit.MILLISECONDS.sleep(sleep);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Retry interrupted", ie);
        }
    }
}
