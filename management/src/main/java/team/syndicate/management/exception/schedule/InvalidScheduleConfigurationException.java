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

package team.syndicate.management.exception.schedule;

import team.syndicate.management.exception.api.ServerException;

import java.util.Arrays;
import java.util.Objects;

public class InvalidScheduleConfigurationException extends ServerException {

    public InvalidScheduleConfigurationException(String message) {
        super(message);
    }

    public static void assertIsNull(final String message, final Object... objects) {
        if (objects == null) {
            return;
        }
        Arrays.stream(objects)
                .filter(Objects::nonNull)
                .findFirst()
                .ifPresent(object -> {
                    throw new InvalidScheduleConfigurationException(message);
                });
    }
}
