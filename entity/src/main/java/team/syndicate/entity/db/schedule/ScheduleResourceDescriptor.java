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

package team.syndicate.entity.db.schedule;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceTag;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.utils.JsonUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

@JsonDeserialize(using = ScheduleResourceDescriptor.ScheduleResourceDescriptorDeserializer.class)
public class ScheduleResourceDescriptor {

    @Field(Fields.RESOURCE_SELECTION_TYPE)
    @JsonProperty(Fields.RESOURCE_SELECTION_TYPE)
    private final ScheduleResourceSelectionType resourceSelectionType;
    @Field(Fields.RESOURCE_TYPE)
    @JsonProperty(Fields.RESOURCE_TYPE)
    private final ScheduleResourceType resourceType;
    @Field(Fields.SELECTION_PARAM)
    @JsonProperty(Fields.SELECTION_PARAM)
    private final Object selectionParam;

    private ScheduleResourceDescriptor(ScheduleResourceSelectionType resourceSelectionType,
                                       ScheduleResourceType resourceType,
                                       Object selectionParam) {
        this.resourceSelectionType = resourceSelectionType;
        this.resourceType = resourceType;
        this.selectionParam = selectionParam;
    }

    public static ScheduleResourceDescriptor all(final ScheduleResourceType resourceType) {
        return new ScheduleResourceDescriptor(ScheduleResourceSelectionType.ALL, resourceType, null);
    }

    public static ScheduleResourceDescriptor specified(final ScheduleResourceType resourceType,
                                                       final Collection<ScheduleResourceLocationInfo> resourceLocationInfos) {
        return new ScheduleResourceDescriptor(ScheduleResourceSelectionType.SPECIFIED, resourceType, resourceLocationInfos);
    }

    public static ScheduleResourceDescriptor tagged(final ScheduleResourceType resourceType, final ScheduleResourceTag tag) {
        return new ScheduleResourceDescriptor(ScheduleResourceSelectionType.TAGGED, resourceType, tag);
    }

    public ScheduleResourceSelectionType getResourceSelectionType() {
        return resourceSelectionType;
    }

    public ScheduleResourceType getResourceType() {
        return resourceType;
    }

    public Object getSelectionParam() {
        return selectionParam;
    }

    @JsonIgnore
    public <T> T getSelectionParamCasted() {
        return (T) selectionParam;
    }


    public static final class Fields {

        public static final String RESOURCE_SELECTION_TYPE = "resourceSelectionType";
        public static final String RESOURCE_TYPE = "resourceType";
        public static final String SELECTION_PARAM = "selectionParam";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }

    public static final class ScheduleResourceDescriptorDeserializer extends JsonDeserializer<ScheduleResourceDescriptor> {

        @Override
        public ScheduleResourceDescriptor deserialize(JsonParser parser, DeserializationContext ctxt) throws IOException, JacksonException {
            final JsonNode node = parser.getCodec().readTree(parser);
            final ScheduleResourceSelectionType resourceSelectionType = ScheduleResourceSelectionType.valueOf(node.get(Fields.RESOURCE_SELECTION_TYPE).asText());
            final ScheduleResourceType resourceType = ScheduleResourceType.valueOf(node.get(Fields.RESOURCE_TYPE).asText());
            return switch (resourceSelectionType) {
                case ALL -> ScheduleResourceDescriptor.all(resourceType);
                case SPECIFIED ->
                        ScheduleResourceDescriptor.specified(resourceType, deserializeResourceLocationInfo(node));
                case TAGGED -> ScheduleResourceDescriptor.tagged(resourceType, deserializeResourceTag(node));
                case null, default ->
                        throw new IllegalArgumentException("Unknown resource selection type: " + resourceSelectionType);
            };
        }

        private Collection<ScheduleResourceLocationInfo> deserializeResourceLocationInfo(final JsonNode node) {
            final JsonNode selectionParamNode = node.get(Fields.SELECTION_PARAM);
            final Iterator<JsonNode> nodeIterator = selectionParamNode.iterator();
            final Collection<ScheduleResourceLocationInfo> result = new ArrayList<>();
            while (nodeIterator.hasNext()) {
                final JsonNode resourceLocationInfoNode = nodeIterator.next();
                final String resourceId = resourceLocationInfoNode.get("resourceId").asText();
                final Map<String, String> resourceLocationInfoMap = JsonUtils.parseJson(
                        resourceLocationInfoNode.get("resourceLocationInfoMap").toString(), new TypeReference<>() {});
                result.add(new ScheduleResourceLocationInfo(resourceId, resourceLocationInfoMap));
            }
            return result;
        }

        private ScheduleResourceTag deserializeResourceTag(final JsonNode node) {
            final JsonNode selectionParamNode = node.get(Fields.SELECTION_PARAM);
            final String key = selectionParamNode.get("key").asText();
            final String value = Optional.ofNullable(selectionParamNode.get("value")).map(JsonNode::asText).orElse(null);
            return new ScheduleResourceTag(key, value);
        }
    }
}
