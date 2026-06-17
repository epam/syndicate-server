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

package team.syndicate.core.service.impl;

import org.springframework.stereotype.Service;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.service.IInMemoryContextHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 08/11/2024
 */
@Service
public class InMemoryContextHandler implements IInMemoryContextHandler {
    private static final Map<String, ChatRequest> ACTIVITY_MAP = new HashMap<>();

    @Override
    public void addRequest(String identifier, ChatRequest chatRequest) {
        ACTIVITY_MAP.put(identifier, chatRequest);
    }

    @Override
    public ChatRequest getChatRequest(String identifier) {
        return ACTIVITY_MAP.get(identifier);
    }

    @Override
    public void releaseRequest(String identifier) {
        ACTIVITY_MAP.remove(identifier);
    }
}
