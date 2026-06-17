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

package team.syndicate.core.command.model.conf;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchContentResponse {

    @JsonProperty("results")
    private List<Content> results;

    @JsonProperty("start")
    private int start;

    @JsonProperty("limit")
    private int limit;

    @JsonProperty("size")
    private int size;

    @JsonProperty("_links")
    private Links links;

    @JsonProperty("_expandable")
    private Expandable expandable;

    // Getters and Setters
    public List<Content> getResults() {
        return results;
    }

    public void setResults(List<Content> results) {
        this.results = results;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public Links getLinks() {
        return links;
    }

    public void setLinks(Links links) {
        this.links = links;
    }

    public Expandable getExpandable() {
        return expandable;
    }

    public void setExpandable(Expandable expandable) {
        this.expandable = expandable;
    }
}
