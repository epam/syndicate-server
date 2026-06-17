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

package team.syndicate.integration.processor.impl.admin.action;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.core.M3ApiAction;

import java.util.Map;

@JsonDeserialize(using = AdminActionDeserializer.class)
public class AdminAction extends M3ApiAction {

    private final String adminActionType;

    public AdminAction(String id, String adminActionType, Map<String, Object> params) {
        super(id, ActionType.EXECUTE_ADMIN_COMMAND, params);
        this.adminActionType = adminActionType;
    }

    public String getAdminActionType() {
        return adminActionType;
    }
}
