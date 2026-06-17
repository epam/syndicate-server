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

package team.syndicate.core.vector.request;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 05/02/2025
 */
public class SimilaritySearchRequest {
    private final Map<String, String> params;
    private final String query;
    private final Integer topK;
    private final Double similarityThreshold;

    private SimilaritySearchRequest(Map<String, String> params, String query, Integer topK, Double similarityThreshold) {
        this.params = params;
        this.query = query;
        this.topK = topK;
        this.similarityThreshold = similarityThreshold;
    }

    public String getQuery() {
        return query;
    }

    public Integer getTopK() {
        return topK;
    }

    public Double getSimilarityThreshold() {
        return similarityThreshold;
    }

    public Map<String, String> getParams() {
        return params;
    }

    public static SimilaritySearchRequestBuilder builder() {
        return new SimilaritySearchRequestBuilder();
    }

    public static class SimilaritySearchRequestBuilder {
        private final Map<String, String> params = new HashMap<>();
        private String query;
        private Integer topK;
        private Double similarityThreshold;

        private SimilaritySearchRequestBuilder() {
        }

        public SimilaritySearchRequestBuilder withFilter(String key, String value) {
            this.params.put(key, value);
            return this;
        }

        public SimilaritySearchRequestBuilder withQuery(String query) {
            this.query = query;
            return this;
        }

        public SimilaritySearchRequestBuilder withTopK(Integer topK) {
            this.topK = topK;
            return this;
        }

        public SimilaritySearchRequestBuilder withSimilarityThreshold(Double similarityThreshold) {
            this.similarityThreshold = similarityThreshold;
            return this;
        }

        public SimilaritySearchRequestBuilder clear() {
            this.params.clear();
            return this;
        }

        public SimilaritySearchRequest build() {
            return new SimilaritySearchRequest(Collections.unmodifiableMap(this.params), query, topK, similarityThreshold);
        }
    }
}
