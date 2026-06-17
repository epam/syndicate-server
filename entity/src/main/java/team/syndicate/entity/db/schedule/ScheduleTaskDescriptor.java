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
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.utils.Asserts;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

@JsonDeserialize(using = ScheduleTaskDescriptor.ScheduleTaskDescriptorDeserializer.class)
public class ScheduleTaskDescriptor {

    public static final String RUN_TIME_PARAM_NAME = "runTime";
    public static final String CRON_PARAM_NAME = "cron";
    public static final String ACTION_PARAM_NAME = "action";
    public static final String SECOND_CRON_PARAM_NAME = "secondCron";
    public static final String SECOND_ACTION_PARAM_NAME = "secondAction";

    @Field(Fields.TASK_TYPE)
    @JsonProperty(Fields.TASK_TYPE)
    private final ScheduleTaskType taskType;
    @Field(Fields.TASK_PARAMS)
    @JsonProperty(Fields.TASK_PARAMS)
    private final Map<String, Object> taskParams;

    private ScheduleTaskDescriptor(ScheduleTaskType taskType, Map<String, Object> taskParams) {
        this.taskType = taskType;
        this.taskParams = taskParams;
    }

    public static ScheduleTaskDescriptor fixed(final Long runTimeMillis,
                                               final ScheduleAction action) {
        Asserts.notNull(runTimeMillis, "runTimeMillis");
        Asserts.notNull(action, "action");
        return new ScheduleTaskDescriptor(ScheduleTaskType.FIXED,
                Map.of(RUN_TIME_PARAM_NAME, runTimeMillis,
                        ACTION_PARAM_NAME, action));
    }

    public static ScheduleTaskDescriptor periodical(final String firstCron,
                                                    final ScheduleAction firstAction,
                                                    final String secondCron,
                                                    final ScheduleAction secondAction) {
        Asserts.notBlank(firstCron, "firstCron");
        Asserts.notNull(firstAction, "firstAction");
        Asserts.notBlank(secondCron, "secondCron");
        Asserts.notNull(secondAction, "secondAction");
        return new ScheduleTaskDescriptor(ScheduleTaskType.PERIODICAL,
                Map.of(CRON_PARAM_NAME, firstCron,
                        ACTION_PARAM_NAME, firstAction,
                        SECOND_CRON_PARAM_NAME, secondCron,
                        SECOND_ACTION_PARAM_NAME, secondAction));
    }

    public static ScheduleTaskDescriptor regular(final String cron,
                                                 final ScheduleAction action) {
        Asserts.notBlank(cron, "cron");
        Asserts.notNull(action, "action");
        return new ScheduleTaskDescriptor(ScheduleTaskType.REGULAR,
                Map.of(CRON_PARAM_NAME, cron,
                        ACTION_PARAM_NAME, action));
    }

    public static ScheduleTaskDescriptor none() {
        return new ScheduleTaskDescriptor(ScheduleTaskType.NONE, Collections.emptyMap());
    }

    public ScheduleTaskType getTaskType() {
        return taskType;
    }

    public Map<String, Object> getTaskParams() {
        return taskParams;
    }

    public ScheduleAction getTaskActionParam(final String paramName) {
        if (ACTION_PARAM_NAME.equalsIgnoreCase(paramName) || SECOND_ACTION_PARAM_NAME.equalsIgnoreCase(paramName)) {
            return (ScheduleAction) taskParams.get(paramName);
        }
        return null;
    }

    @JsonIgnore
    public Collection<ScheduleAction> getTaskActions() {
        return Stream.of(taskParams.get(ACTION_PARAM_NAME), taskParams.get(SECOND_ACTION_PARAM_NAME))
                .filter(Objects::nonNull)
                .map(ScheduleAction.class::cast)
                .toList();
    }

    public String getTaskCronParam(final String paramName) {
        if (CRON_PARAM_NAME.equalsIgnoreCase(paramName) || SECOND_CRON_PARAM_NAME.equalsIgnoreCase(paramName)) {
            return (String) taskParams.get(paramName);
        }
        return null;
    }

    @JsonIgnore
    public Long getTaskRunTimeParam() {
        return (Long) taskParams.get(RUN_TIME_PARAM_NAME);
    }

    public enum ScheduleTaskType {
        FIXED, PERIODICAL, REGULAR, NONE
    }

    public static final class Fields {

        public static final String TASK_TYPE = "taskType";
        public static final String TASK_PARAMS = "taskParams";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }

    public static final class ScheduleTaskDescriptorDeserializer extends JsonDeserializer<ScheduleTaskDescriptor> {

        private static final Function<JsonNode, String> JSON_NODE_TO_STRING = JsonNode::asText;
        private static final Function<JsonNode, Long> JSON_NODE_TO_LONG = JsonNode::asLong;
        private static final Function<JsonNode, ScheduleAction> JSON_NODE_TO_SCHEDULE_ACTION = JSON_NODE_TO_STRING.andThen(ScheduleAction::valueOf);

        @Override
        public ScheduleTaskDescriptor deserialize(final JsonParser parser, final DeserializationContext ctxt)
                throws IOException {
            final JsonNode node = parser.getCodec().readTree(parser);
            final String taskTypeString = node.get(Fields.TASK_TYPE).asText();
            final JsonNode taskParamsNode = node.get(Fields.TASK_PARAMS);
            final Map<String, Object> taskParams = HashMap.newHashMap(4);
            deserializeTaskParam(taskParamsNode, RUN_TIME_PARAM_NAME, JSON_NODE_TO_LONG, taskParams);
            deserializeTaskParam(taskParamsNode, CRON_PARAM_NAME, JSON_NODE_TO_STRING, taskParams);
            deserializeTaskParam(taskParamsNode, SECOND_CRON_PARAM_NAME, JSON_NODE_TO_STRING, taskParams);
            deserializeTaskParam(taskParamsNode, ACTION_PARAM_NAME, JSON_NODE_TO_SCHEDULE_ACTION, taskParams);
            deserializeTaskParam(taskParamsNode, SECOND_ACTION_PARAM_NAME, JSON_NODE_TO_SCHEDULE_ACTION, taskParams);
            return new ScheduleTaskDescriptor(ScheduleTaskType.valueOf(taskTypeString), taskParams);
        }

        private <T> void deserializeTaskParam(final JsonNode node, final String fieldName,
                                              final Function<JsonNode, T> conversion,
                                              final Map<String, Object> resultTaskParams) {
            Optional.ofNullable(node.get(fieldName)).map(conversion).ifPresent(param -> resultTaskParams.put(fieldName, param));
        }
    }
}
