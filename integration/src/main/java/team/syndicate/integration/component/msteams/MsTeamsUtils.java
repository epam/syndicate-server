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

package team.syndicate.integration.component.msteams;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.maestro3.sdk.internal.util.JsonUtils;
import org.apache.commons.text.StringSubstitutor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @author Yevhen Nadin
 * Created on 5/29/24
 */
public final class MsTeamsUtils {

    private static final String ROOT_PREFIX = "";
    private static final String MESSAGE_LINK_TEMPLATE = "https://teams.microsoft.com/l/message/%s/%s";


    private MsTeamsUtils() {
        throw new IllegalStateException("Instantiation forbidden");
    }

    public static String buildMsgUrl(String group, String msgId) {
        return String.format(MESSAGE_LINK_TEMPLATE, group, msgId);
    }

    public static String composeMessage(String messageTemplateJson, Map<String, Object> params) {
        Map<String, Object> flatParams = flattenedMap(params);
        StringSubstitutor substitutor = new StringSubstitutor(flatParams);
        String result = substitutor.replace(messageTemplateJson);
        JsonNode jsonNode = replaceBooleanAttributesNodes(JsonUtils.parseJsonToJsonNode(result), "isVisible");
        return jsonNode != null ? jsonNode.toString() : "{}";
    }

    private static Map<String, Object> flattenedMap(Map<String, Object> source) {
        JsonNode root = JsonUtils.convertToJsonNode(source);
        ObjectNode flatRoot = new ObjectNode(new JsonNodeFactory(true));
        flatten(ROOT_PREFIX, root, flatRoot);
        return JsonUtils.convertToObject(flatRoot, new TypeReference<HashMap<String, Object>>() {
        });
    }

    private static void flatten(String prefix, JsonNode element, ObjectNode flatRoot) {
        if (element == null) {
            return;
        }
        if (element.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fieldsIterator = element.fields();
            while (fieldsIterator.hasNext()) {
                Map.Entry<String, JsonNode> entry = fieldsIterator.next();
                String fieldName = entry.getKey();
                JsonNode value = entry.getValue();
                flatten(prefix.isEmpty() ? fieldName : prefix + "." + fieldName, value, flatRoot);
            }
        } else if (element.isArray()) {
            for (int i = 0; i < element.size(); i++) {
                flatten(prefix + "[" + i + "]", element.get(i), flatRoot);
            }
        }

        // add simple values and redundant non-root elements
        // to be able to substitute complex objects and arrays
        if (element.isValueNode() || !ROOT_PREFIX.equals(prefix)) {
            flatRoot.set(prefix, element);
        }
    }

    private static JsonNode replaceBooleanAttributesNodes(JsonNode jsonNode, String attributeName) {
        if (jsonNode == null) {
            return null;
        }
        if (jsonNode.isArray()) {
            for (JsonNode field : jsonNode) {
                replaceBooleanAttributesNodes(field, attributeName);
            }
        } else if (jsonNode.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fieldsIterator = jsonNode.fields();
            while (fieldsIterator.hasNext()) {
                Map.Entry<String, JsonNode> pair = fieldsIterator.next();
                String currentAttributeName = pair.getKey();
                JsonNode currentValue = pair.getValue();
                if (currentValue != null && currentAttributeName.equals(attributeName)) {
                    ((ObjectNode) jsonNode).put(attributeName, currentValue.asBoolean());
                } else {
                    replaceBooleanAttributesNodes(currentValue, attributeName);
                }
            }
        }
        return jsonNode;
    }

    public static class TableItem {
        private static final String TYPE = "TextBlock";
        private static final boolean WRAP = true;
        private final String text;
        private final String weight;

        public TableItem(String text, boolean bold) {
            this.text = text;
            this.weight = bold ? "Bolder" : "Default";
        }

        public String getType() {
            return TYPE;
        }

        public boolean isWrap() {
            return WRAP;
        }

        public String getText() {
            return text;
        }

        public String getWeight() {
            return weight;
        }
    }

    public static class TableCell {
        private static final String TYPE = "TableCell";
        private final List<TableItem> items = new ArrayList<>();

        public List<TableItem> getItems() {
            return items;
        }

        public String getType() {
            return TYPE;
        }
    }

    public static class TableRow {
        private static final String TYPE = "TableRow";
        private final List<TableCell> cells = new ArrayList<>();

        public List<TableCell> getCells() {
            return cells;
        }

        public String getType() {
            return TYPE;
        }
    }
}
