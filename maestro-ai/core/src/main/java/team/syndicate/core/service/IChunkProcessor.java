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

package team.syndicate.core.service;

import team.syndicate.core.model.RagContextSetting;
import team.syndicate.core.model.RagContextUpdateRequest;
import team.syndicate.core.model.RagContextUpdateResponse;

/**
 * @author Serhii Akhmetshin
 * Created: 31/03/2025
 */
public interface IChunkProcessor {
    void update(RagContextUpdateResponse responseToFill, RagContextUpdateRequest request);

    RagContextSetting.RagContextMode getMode();
}
