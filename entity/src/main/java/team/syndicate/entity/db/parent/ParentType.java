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

package team.syndicate.entity.db.parent;

import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Stream;

public enum ParentType {

    PRIMARY(true, Set.of(ApplicationType.AWS_INSTANCE_PROFILE, ApplicationType.AWS_CREDENTIALS)),
    REPORTING(false, Set.of(ApplicationType.AWS_INSTANCE_PROFILE, ApplicationType.AWS_CREDENTIALS, ApplicationType.AWS_ROLE));

    private final boolean allowMultiple;
    private final Collection<ApplicationType> supportedApplicationTypes;

    ParentType(boolean allowMultiple, Collection<ApplicationType> supportedApplicationTypes) {
        this.allowMultiple = allowMultiple;
        this.supportedApplicationTypes = supportedApplicationTypes;
    }

    public boolean isAllowMultiple() {
        return allowMultiple;
    }

    public Collection<ApplicationType> getSupportedApplicationTypes() {
        return supportedApplicationTypes;
    }

    public static ParentType fromString(final String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }

        return Stream.of(values())
                .filter(type -> type.name().equalsIgnoreCase(value))
                .findFirst()
                .orElse(null);
    }

    public boolean supportApplicationType(final String applicationType) {
        final ApplicationType type = ApplicationType.fromString(applicationType);
        if (applicationType == null) {
            return false;
        }
        return supportedApplicationTypes.contains(type);
    }
}
