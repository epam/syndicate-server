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

package team.syndicate.core.vector.service;

import team.syndicate.core.vector.model.VectorDocumentModel;
import team.syndicate.core.vector.request.DeleteRequest;
import team.syndicate.core.vector.request.SimilaritySearchRequest;

import java.util.List;

/**
 * @author Serhii Akhmetshin
 * Created: 05/02/2025
 */
public interface IVectorService {
    void recreateIndex();

    void dropAllByPrefix();

    List<VectorDocumentModel> similaritySearch(SimilaritySearchRequest request);

    void delete(DeleteRequest request);

    void addDocument(List<VectorDocumentModel> models);
}
