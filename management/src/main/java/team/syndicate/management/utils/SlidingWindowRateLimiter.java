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

package team.syndicate.management.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import team.syndicate.utils.Asserts;

import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

public class SlidingWindowRateLimiter {

    private static final Logger LOG = LoggerFactory.getLogger(SlidingWindowRateLimiter.class);

    private final int permitsPerSecond;
    private final NavigableMap<Long, Integer> permitTimestamps = new TreeMap<>();

    /**
     * Initializes the sliding window rate limiter.
     *
     * @param permitsPerSecond Maximum permits allowed per rolling second
     */
    public SlidingWindowRateLimiter(int permitsPerSecond) {
        this.permitsPerSecond = permitsPerSecond;
    }

    /**
     * Reserves the specified number of permits.
     * If permits are immediately available, they are granted; otherwise, the required permits are reserved
     * dynamically across future timestamps while respecting all rolling-second window limits.
     *
     * @param permits Number of permits to reserve
     * @return true if permits were either granted or reserved, false otherwise
     */
    public synchronized boolean tryReserve(final int permits) {
        Asserts.isPositive(permits, "permits");
        Asserts.isTrue(permits <= 50, "permits must be less than or equal to 50"); // todo move to constructor
        final long now = System.currentTimeMillis();

        // Step 1: Clean up old/expired permits outside the sliding window
        final long oneSecondAgo = now - TimeUnit.SECONDS.toMillis(1);
        permitTimestamps.headMap(oneSecondAgo, true).clear();

        // Step 2: Check if future reservations exist (key > now)
        if (!permitTimestamps.tailMap(now, false).isEmpty()) {
            LOG.debug("Reservation denied. Future reservations exist — no capacity available.");
            return false;
        }

        // Step 3: Sum permits used only for the current rolling window
        final int permitsUsedInWindow = permitTimestamps.headMap(now, true).values()
                .stream().mapToInt(Integer::intValue).sum();

        // Step 4: Check if at least one permit is currently available
        if (permitsUsedInWindow >= permitsPerSecond) {
            LOG.warn("Reservation denied. No permits are currently available.");
            return false;
        }

        // Step 5: Grant all available permits immediately
        final int permitsAvailableNow = Math.min(permits, permitsPerSecond - permitsUsedInWindow);
        if (permitsAvailableNow > 0) {
            LOG.debug("Granted {} permits immediately.", permitsAvailableNow);
            permitTimestamps.merge(now, permitsAvailableNow, Integer::sum);
        }

        // Step 6: Distribute remaining permits across future timestamps dynamically
        final int permitsToReserve = permits - permitsAvailableNow;
        if (permitsToReserve > 0) {
            final boolean reservedSuccessfully = reserveFutureTokens(permitsToReserve, now);
            if (!reservedSuccessfully) {
                LOG.error("Reservation failed for remaining {} permits.", permitsToReserve);
            }
        }

        return true;
    }

    /**
     * Reserves the specified number of permits across future timestamps while respecting
     * all rolling-second constraints.
     *
     * @param permitsToReserve Number of permits to distribute across future timestamps
     * @param now              Current timestamp in milliseconds
     * @return true if the permits were successfully reserved, false otherwise
     */
    private boolean reserveFutureTokens(int permitsToReserve, long now) {
        long millisPerPermit = TimeUnit.SECONDS.toMillis(1) / permitsPerSecond;

        // Start from the first future timestamp based on the recovery interval
        long futureTimestamp = permitTimestamps.lastKey() + millisPerPermit;

        while (permitsToReserve > 0) {
            final long rollingWindowStart = futureTimestamp - TimeUnit.SECONDS.toMillis(1);
            final int permitsUsedInWindow = permitTimestamps.subMap(rollingWindowStart, true, futureTimestamp, true)
                    .values()
                    .stream()
                    .mapToInt(Integer::intValue)
                    .sum();

            // Check if the future timestamp can accommodate more permits within the sliding window
            if (permitsUsedInWindow < permitsPerSecond) {
                // Reserve as many permits as possible at this timestamp
                final int permitsToAllocate = Math.min(permitsPerSecond - permitsUsedInWindow, permitsToReserve);
                permitTimestamps.merge(futureTimestamp, permitsToAllocate, Integer::sum);
                permitsToReserve -= permitsToAllocate;

                LOG.debug("[INFO] Reserved {} permits for future timestamp: {}", permitsToAllocate, futureTimestamp);
            }

            futureTimestamp += millisPerPermit;

            // Safety: Prevent infinite loops if permits cannot reasonably fit
            if (futureTimestamp - now > TimeUnit.SECONDS.toMillis(10)) { // todo use max permits to issue * millis for permit
                LOG.error("[ERROR] Unable to reserve permits in the rolling window constraints.");
                return false;
            }
        }

        return true;
    }
}
