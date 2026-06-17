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

package team.syndicate.reporting.util;

public final class TemplatePathUtils {

    public static final String SYSTEM_SHARED_RESOURCES_PREFIX = "system/shared-resources/";
    private static final String USER_RESOURCES_PREFIX_PATTERN = "user-templates/%s/%s";
    private static final String EXTENSION_SUFFIX = ".ftl";

    private TemplatePathUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static String buildTemplatePath(final String owner, final String shortName) {
        return String.format(USER_RESOURCES_PREFIX_PATTERN, owner, shortName) + EXTENSION_SUFFIX;
    }

    public static String getTemplateFullName(final String owner, final String shortName) {
        if (shortName.startsWith(SYSTEM_SHARED_RESOURCES_PREFIX)) {
            return shortName + EXTENSION_SUFFIX;
        }
        return String.format(USER_RESOURCES_PREFIX_PATTERN, owner, shortName) + EXTENSION_SUFFIX;
    }

    public static String normalizeTemplateFullName(final String fullName) {
        final int index = fullName.indexOf(SYSTEM_SHARED_RESOURCES_PREFIX);
        if (index < 0) {
            return fullName;
        }

        return fullName.substring(index);
    }
}
