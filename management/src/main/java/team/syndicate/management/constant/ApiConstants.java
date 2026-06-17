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

package team.syndicate.management.constant;

import java.util.stream.Stream;

public final class ApiConstants {

    // Auth
    public static final String AUTH_ROOT_PREFIX = "/auth";
    public static final String AUTH_LOGIN = "/login";

    // Extension
    public static final String EXTENSION_ROOT_PREFIX = "/extension";

    // Reporting
    public static final String REPORTING_ROOT_PREFIX = "/reporting";
    public static final String REPORTING_USER_TEMPLATES_PATH = REPORTING_ROOT_PREFIX + "/templates";
    public static final String REPORTING_SHARED_RESOURCES_PATH = REPORTING_ROOT_PREFIX + "/system-resources";
    public static final String REPORTING_MAIL_SENDING_PATH = REPORTING_ROOT_PREFIX + "/notifications/send";

    // Version
    public static final String VERSION_ROOT_PREFIX = "/version";

    public static final String API_CONTROLLER_SUFFIX = "/v3";
    public static final String CHEF_CONTROLLER_SUFFIX = "/chef";

    // url params
    public static final String TEMPLATE_ID = "templateId";

    public static final String[] PUBLIC_URI_PATTERNS = Stream.of(
                    AUTH_ROOT_PREFIX,
                    VERSION_ROOT_PREFIX,
                    API_CONTROLLER_SUFFIX,
                    CHEF_CONTROLLER_SUFFIX)
            .map(uri -> uri + "/**")
            .toArray(String[]::new);

    public static String getResourceUri(final String path, final String resourceId) {
        return String.join("/", path, resourceId);
    }

    private ApiConstants() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }
}
