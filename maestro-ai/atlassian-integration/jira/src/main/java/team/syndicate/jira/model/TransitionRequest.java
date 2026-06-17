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
import team.syndicate.utils.StringUtils;

import java.util.Map;

public class TransitionRequest {
    @JsonProperty("transition")
    private Transition transition;
    @JsonProperty("fields")
    private Fields fields;

    public TransitionRequest(int transitionId, String resolution) {
        this.transition = new Transition(transitionId);
        if (StringUtils.isNotBlank(resolution)) {
            this.fields = new Fields(resolution);
        }
    }

    public Transition getTransition() {
        return transition;
    }

    public Fields getFields() {
        return fields;
    }

    private static class Transition {
        @JsonProperty("id")
        private String id;

        public Transition(int id) {
            this.id = String.valueOf(id);
        }

        public String getId() {
            return id;
        }
    }

    private static class Fields {
        @JsonProperty("resolution")
        private Map<String, String> resolution;

        public Fields(String resolution) {
            this.resolution = Map.of("name", resolution);
        }

        public Map<String, String> getResolution() {
            return resolution;
        }
    }
}