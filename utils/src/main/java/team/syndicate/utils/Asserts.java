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

package team.syndicate.utils;

import java.util.Collection;
import java.util.Map;

public final class Asserts {

    private Asserts() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static void notBlank(String paramValue, String paramName) {
        if (StringUtils.isBlank(paramValue)) {
            throw new IllegalArgumentException(String.format("%s cannot be null or empty", paramName));
        }
    }

    public static void notNull(Object object, String paramName) {
        if (object == null) {
            throw new IllegalArgumentException(String.format("%s cannot be null", paramName));
        }
    }

    public static void notEmpty(Collection<?> collection, String paramName) {
        if (CollectionUtils.isEmpty(collection)) {
            throw new IllegalArgumentException(String.format("%s cannot be empty", paramName));
        }
    }

    public static void notEmpty(Map<?, ?> collection, String paramName) {
        if (CollectionUtils.isEmpty(collection)) {
            throw new IllegalArgumentException(String.format("%s cannot be empty", paramName));
        }
    }

    public static void isTrue(boolean value, String message) {
        if (!value) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void isFalse(boolean value, String message) {
        if (value) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void notNegative(long value, String paramName) {
        if (value < 0) {
            throw new IllegalArgumentException(String.format("%s cannot be negative", paramName));
        }
    }

    public static void isPositive(long value, String paramName) {
        if (value <= 0) {
            throw new IllegalArgumentException(String.format("%s cannot be negative or zero", paramName));
        }
    }

    public static void isPositive(Integer value, String paramName) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(String.format("%s cannot be negative or zero", paramName));
        }
    }
}
