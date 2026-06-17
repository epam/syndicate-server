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

package team.syndicate.integration.component;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.core.M3ApiAction;
import team.syndicate.integration.processor.impl.admin.action.AdminAction;

import java.util.Map;

public record RawAction(String id, String type, Map<String, Object> params, int customTimeoutMillis) {

    public M3ApiAction toM3ApiAction() {
        return new M3ApiAction(id, ActionType.valueOf(type), params);
    }

    public AdminAction toAdminAction() {
        return new AdminAction(id, type, params);
    }
}
