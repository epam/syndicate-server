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

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.stereotype.Service;
import team.syndicate.core.service.IChatContextHolder;
import team.syndicate.core.utils.ChatDialogContext;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/**
 * @author Serhii Akhmetshin
 * Created: 08/07/2024
 */
@Service
public class ChatContextHolder implements IChatContextHolder {
    private static final Cache<String, ChatDialogContext> CACHE = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofHours(1))
            .maximumSize(100)
            .build();

    @Override
    public void put(String key, ChatDialogContext context) {
        CACHE.put(key, context);
    }

    @Override
    public ChatDialogContext get(String key, Callable<ChatDialogContext> loader) throws ExecutionException {
        return CACHE.get(key, loader);
    }

    @Override
    public void clean(String key) {
        CACHE.invalidate(key);
    }
}
