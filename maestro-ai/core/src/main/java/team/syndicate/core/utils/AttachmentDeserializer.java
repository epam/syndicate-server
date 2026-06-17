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

package team.syndicate.core.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.microsoft.bot.schema.Attachment;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 08/07/2024
 */
public class AttachmentDeserializer extends JsonDeserializer<Attachment> {
    private static final ObjectMapper BASE_SERIALIZER = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .build();

    public AttachmentDeserializer() {
    }

    @Override
    public Attachment deserialize(JsonParser jp, DeserializationContext ctxt)
            throws IOException, JsonProcessingException {
        Attachment attachment = BASE_SERIALIZER.readValue(jp, Attachment.class);
        Object content = attachment.getContent();
        if (content instanceof Map) {
            transformMap((Map<String, Object>) content);
        }
        return attachment;
    }

    public static void transformMap(Map<String, Object> map) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof List) {
                entry.setValue(convertListToArray((List<?>) value));
            } else if (value instanceof Map) {
                transformMap((Map<String, Object>) value);
                entry.setValue(convertJsonNode((Map<String, Object>) value));
            }
        }
    }

    private static Object convertJsonNode(Map<String, Object> value) {
       return ChatUtils.ACTIVITY_MAPPER.convertValue(value, ObjectNode.class);
    }

    private static Object[] convertListToArray(List<?> list) {
        return list.toArray();
    }
}
