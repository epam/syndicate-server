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

package team.syndicate.jira.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LabelUpdateRequest {
    @JsonProperty("update")
    private Map<String, List<LabelChange>> update;

    public LabelUpdateRequest(LabelAction action, List<String> labels) {
        List<LabelChange> list = new ArrayList<>();
        this.update = Map.of("labels", list);
        switch (action) {
            case ADD -> {
                for (String label : labels) {
                    list.add(new AddLabelChange(label));
                }
            }
            case REMOVE -> {
                for (String label : labels) {
                    list.add(new RemoveLabelChange(label));
                }
            }
            case SET -> list.add(new SetLabelChange(labels));
            default -> throw new RuntimeException("Unknown label action");
        }
    }

    public Map<String, List<LabelChange>> getUpdate() {
        return update;
    }

    public static LabelUpdateRequest setRequest(List<String> labels) {
        return new LabelUpdateRequest(LabelAction.SET, labels);
    }

    public static LabelUpdateRequest addRequest(List<String> labels) {
        return new LabelUpdateRequest(LabelAction.ADD, labels);
    }

    public static LabelUpdateRequest removeRequest(List<String> labels) {
        return new LabelUpdateRequest(LabelAction.REMOVE, labels);
    }

    private interface LabelChange {
    }

    private static class SetLabelChange implements LabelChange {
        @JsonProperty("set")
        private List<String> labels;

        public SetLabelChange(List<String> labels) {
            this.labels = labels;
        }

        public List<String> getLabels() {
            return labels;
        }
    }

    private static class AddLabelChange implements LabelChange {
        @JsonProperty("add")
        private String label;

        public AddLabelChange(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private static class RemoveLabelChange implements LabelChange {
        @JsonProperty("remove")
        private String label;

        public RemoveLabelChange(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public enum LabelAction {
        ADD, SET, REMOVE;
    }
}