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

package team.syndicate.management.exception.api;

import java.net.HttpURLConnection;

public class ResourceNotFoundException extends ServerException {

    private static final String DEFAULT_ERROR_MESSAGE = "Resource not found";
    private static final String DETAILED_ERROR_MESSAGE = "%s %s not found";

    public ResourceNotFoundException() {
        this(DEFAULT_ERROR_MESSAGE);
    }

    public ResourceNotFoundException(String message) {
        super(message, HttpURLConnection.HTTP_NOT_FOUND);
    }

    public ResourceNotFoundException(String resourceType, String identifier) {
        this(String.format(DETAILED_ERROR_MESSAGE, resourceType, identifier));
    }

    public static ResourceNotFoundException tenant(String identifier) {
        return new ResourceNotFoundException(String.format(DETAILED_ERROR_MESSAGE, "Tenant", identifier));
    }

    public static ResourceNotFoundException region(String identifier) {
        return new ResourceNotFoundException(String.format(DETAILED_ERROR_MESSAGE, "Region", identifier));
    }
}
