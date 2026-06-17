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

package team.syndicate.core.model;

import java.util.List;

public class Shift {
    private String start;
    private String end;
    private String channel;
    private List<AadEntry> supportAgents;

    public Shift(String start, String end, String channel, List<AadEntry> supportAgents) {
        this.start = start;
        this.end = end;
        this.channel = channel;
        this.supportAgents = supportAgents;
    }

    public Shift() {
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getStart() {
        return start;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public String getEnd() {
        return end;
    }

    public void setEnd(String end) {
        this.end = end;
    }

    public List<AadEntry> getSupportAgents() {
        return supportAgents;
    }

    public void setSupportAgents(List<AadEntry> supportAgents) {
        this.supportAgents = supportAgents;
    }
}
