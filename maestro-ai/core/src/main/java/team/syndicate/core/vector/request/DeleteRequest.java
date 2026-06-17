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

import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * @author Serhii Akhmetshin
 * Created: 05/02/2025
 */
public class DeleteRequest {
    private final Map<String, String> params;
    private final Set<String> ids;

    private DeleteRequest(Map<String, String> params, Set<String> ids) {
        this.params = params;
        this.ids = ids;
        Asserts.isFalse(params == null && ids == null, "Params or ids must be specified");
    }

    public Map<String, String> getParams() {
        return params;
    }

    public Set<String> getIds() {
        return ids;
    }

    public static DeleteRequestBuilder builder() {
        return new DeleteRequestBuilder();
    }

    public static class DeleteRequestBuilder {
        private DeleteRequestBuilder() {
        }

        public DeleteByIdRequestBuilder deleteById() {
            return new DeleteByIdRequestBuilder();
        }

        public DeleteByFiltersRequestBuilder deleteByFilters() {
            return new DeleteByFiltersRequestBuilder();
        }
    }

    public static class DeleteByIdRequestBuilder {
        private final Set<String> ids = new HashSet<>();

        private DeleteByIdRequestBuilder() {
        }

        public DeleteByIdRequestBuilder withId(String id) {
            this.ids.add(id);
            return this;
        }

        public DeleteByIdRequestBuilder withIds(Collection<String> ids) {
            this.ids.addAll(ids);
            return this;
        }

        public DeleteRequest build() {
            return new DeleteRequest(null, Collections.unmodifiableSet(this.ids));
        }
    }

    public static class DeleteByFiltersRequestBuilder {
        private final Map<String, String> params = new HashMap<>();

        private DeleteByFiltersRequestBuilder() {
        }

        public DeleteByFiltersRequestBuilder withFilter(String key, String value) {
            this.params.put(key, value);
            return this;
        }

        public DeleteRequest build() {
            return new DeleteRequest(Collections.unmodifiableMap(this.params), null);
        }
    }
}
