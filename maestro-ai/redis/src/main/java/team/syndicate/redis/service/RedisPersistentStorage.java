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

package team.syndicate.redis.service;

import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import team.syndicate.core.service.IPersistentContextStorage;
import team.syndicate.utils.JsonUtils;
import team.syndicate.utils.StringUtils;

/**
 * @author Serhii Akhmetshin
 * Created: 07/04/2025
 */
@Service
public class RedisPersistentStorage implements IPersistentContextStorage {
    private static final Logger LOG = LoggerFactory.getLogger(RedisPersistentStorage.class);
    private final StringRedisTemplate redisTemplate;

    @Autowired
    public RedisPersistentStorage(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public <OBJ> void put(String key, OBJ messages) {
        redisTemplate.opsForValue().set(key, JsonUtils.convertToJson(messages));
    }

    @Override
    public <OBJ> OBJ get(String key, TypeReference<OBJ> reference) {
        if (StringUtils.isBlank(key)) {
            return null;
        }
        String json = redisTemplate.opsForValue().get(key);
        if (json == null) {
            return null;
        }
        try {
            return JsonUtils.parseJson(json, reference);
        } catch (Exception e) {
            LOG.error("Failed to convert object by key {} to {}", key, reference.getType().getTypeName());
            return null;
        }
    }

    @Override
    public boolean isPresent(String key) {
        return redisTemplate.opsForValue().get(key) != null;
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(key);
    }
}
