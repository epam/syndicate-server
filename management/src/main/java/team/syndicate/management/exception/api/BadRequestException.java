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

import team.syndicate.utils.StringUtils;

import java.net.HttpURLConnection;
import java.util.Objects;
import java.util.Optional;

public class BadRequestException extends ServerException {

    private static final String DEFAULT_BAD_REQUEST_ERROR_MESSAGE = "Bad request";

    public BadRequestException() {
        this(DEFAULT_BAD_REQUEST_ERROR_MESSAGE);
    }

    public BadRequestException(String message) {
        super(message, HttpURLConnection.HTTP_BAD_REQUEST);
    }

    public static void checkNotBlank(String paramValue, String paramName) {
        if (StringUtils.isBlank(paramValue)) {
            throw new BadRequestException(String.format("Parameter %s can not be null or empty", paramName));
        }
    }

    public static void checkNotNull(Object value, String paramName) {
        if (value == null) {
            throw new BadRequestException(String.format("Parameter %s can not be null", paramName));
        }
    }

    public static void checkOneSpecified(String paramValue, boolean flagValue, String message) {
        if (StringUtils.isNotBlank(paramValue) == flagValue) {
            throw new BadRequestException(message);
        }
    }

    public static void checkEqual(Object first, Object second, String message) {
        if (!Objects.equals(first, second)) {
            throw new BadRequestException(message);
        }
    }

    public static void checkUnsupportedParam(Object paramValue, String paramName) {
        if (paramValue != null) {
            throw new BadRequestException(String.format("Parameter %s not supported", paramName));
        }
    }

    public static void checkUnsupportedParam(Boolean paramValue, String paramName) {
        if (Optional.ofNullable(paramValue).orElse(false)) {
            throw new BadRequestException(String.format("Flag parameter %s not supported", paramName));
        }
    }
}
