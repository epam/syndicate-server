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

package team.syndicate.entity.reporting.params;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class GetSystemSharedResourceParams {

    @NotBlank(message = "ID must not be blank")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "ID can only contain letters, numbers, underscores, and hyphens")
    @Size(max = 50, message = "ID must not exceed 50 characters")
    private String id;

    public String getId() {
        return id;
    }

    public GetSystemSharedResourceParams withId(String id) {
        this.id = id;
        return this;
    }
}
