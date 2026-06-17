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

package team.syndicate.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.joda.JodaModule;

import java.util.Map;
import java.util.Optional;

public final class JsonUtils {

    public static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<Map<String, Object>>() {
    };

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN, true)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
            .configure(DeserializationFeature.FAIL_ON_MISSING_EXTERNAL_TYPE_ID_PROPERTY, false)
            .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
            .disable(SerializationFeature.INDENT_OUTPUT)
            .registerModule(new JodaModule());

    private JsonUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static <T> T parseJson(String json, TypeReference<T> typeReference) {
        return Optional.ofNullable(json).map(input -> parseNonNullableJson(json, typeReference))
                .orElse(null);
    }

    public static <T> T parseMap(Map<String, ?> params, Class<T> clazz) {
        try {
            return OBJECT_MAPPER.convertValue(params, clazz);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse JSON", e);
        }
    }

    public static <T> T objectToMap(Map<String, ?> params, Class<T> clazz) {
        try {
            return OBJECT_MAPPER.convertValue(params, clazz);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse JSON", e);
        }
    }

    public static <T> Map<String, Object> objectToMap(T data) {
        String json = convertToJson(data);
        return parseJson(json, MAP_TYPE);
    }

    private static <T> T parseNonNullableJson(String json, TypeReference<T> typeReference) {
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to parse JSON", e);
        }
    }

    public static <T> T parseJson(String json, Class<T> desiredClass) {
        return Optional.ofNullable(json).map(input -> parseNonNullableJson(json, desiredClass))
                .orElse(null);
    }

    private static <T> T parseNonNullableJson(String json, Class<T> desiredClass) {
        try {
            return OBJECT_MAPPER.readValue(json, desiredClass);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to parse JSON", e);
        }
    }

    public static JsonNode parseJsonToJsonNode(String json) {
        return Optional.ofNullable(json).map(input -> {
            try {
                return OBJECT_MAPPER.readTree(json);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Failed to parse JSON", e);
            }
        }).orElse(null);
    }

    public static <T> T convertValue(Object value, TypeReference<T> typeReference) {
        return OBJECT_MAPPER.convertValue(value, typeReference);
    }

    public static <T> T convertValue(Object value, Class<T> desiredClass) {
        return OBJECT_MAPPER.convertValue(value, desiredClass);
    }

    public static String convertToJson(Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to convert object to JSON", e);
        }
    }

    public static <T> JsonNode convertToJsonNode(T object) {
        try {
            return OBJECT_MAPPER.valueToTree(object);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to convert object to JSON node", e);
        }
    }

    public static <T> T convertToObject(JsonNode jsonNode, TypeReference<T> typeReference) {
        try {
            return OBJECT_MAPPER.readerFor(typeReference).readValue(jsonNode);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to convert JSON node to object", e);
        }
    }
}
