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

package team.syndicate.redis.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.aggregation.RedactOperation;
import org.springframework.stereotype.Service;
import redis.clients.jedis.JedisPooled;
import redis.clients.jedis.exceptions.JedisDataException;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;
import team.syndicate.core.vector.model.VectorDocumentModel;
import team.syndicate.core.vector.request.DeleteRequest;
import team.syndicate.core.vector.request.SimilaritySearchRequest;
import team.syndicate.core.vector.service.IVectorService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Serhii Akhmetshin
 * Created: 05/02/2025
 */
@Service
public class RedisVectorStore implements IVectorService {
    private static final Logger LOG = LoggerFactory.getLogger(RedactOperation.class);
    private VectorStore vectorStore;
    private JedisPooled jedisPooled;
    private String index;
    private String prefix;

    @Autowired
    public RedisVectorStore(VectorStore vectorStore, JedisPooled jedisPooled,
                            @Value("${spring.ai.vectorstore.redis.index}") String index,
                            @Value("${spring.ai.vectorstore.redis.prefix}") String prefix) {
        this.vectorStore = vectorStore;
        this.jedisPooled = jedisPooled;
        this.prefix = prefix;
        this.index = index;
    }

    @Override
    public void recreateIndex() {
        try {
            jedisPooled.ftDropIndex(index);
        } catch (JedisDataException e) {
            if (e.getMessage().contains("no such index") || e.getMessage().contains("Unknown Index name")) {
                LOG.info("Index not found");
            } else {
                throw e;
            }
        }
        ((org.springframework.ai.vectorstore.redis.RedisVectorStore) vectorStore).afterPropertiesSet();
        LOG.info("Index created");
    }

    @Override
    public void dropAllByPrefix() {
        try {
            String cursor = "0";
            do {
                // SCAN <cursor> MATCH doc:* COUNT 100
                ScanResult<String> scanResult = jedisPooled.scan(cursor, new ScanParams().match(prefix + "*").count(100));
                cursor = scanResult.getCursor();

                for (String key : scanResult.getResult()) {
                    jedisPooled.del(key);
                }
            } while (!"0".equals(cursor));
        } catch (
                JedisDataException e) {
            LOG.error("Failed to purge db");
        }
    }

    @Override
    public List<VectorDocumentModel> similaritySearch(SimilaritySearchRequest request) {
        Map<String, String> filters = request.getParams();
        FilterExpressionBuilder.Op filter = getFilter(filters);
        SearchRequest.Builder searchRequestBuilder = SearchRequest.builder()
                .filterExpression(filter != null ? filter.build() : null);
        if (StringUtils.isNotBlank(request.getQuery())) {
            searchRequestBuilder.query(request.getQuery());
        }
        if (request.getSimilarityThreshold() != null) {
            if (Double.compare(request.getSimilarityThreshold(), 0.0) == 0) {
                searchRequestBuilder.similarityThresholdAll();
            } else {
                searchRequestBuilder.similarityThreshold(request.getSimilarityThreshold());
            }
        }
        if (request.getTopK() != null) {
            searchRequestBuilder.topK(request.getTopK());
        }
        List<Document> documents = vectorStore.similaritySearch(searchRequestBuilder.build());
        if (documents == null || CollectionUtils.isEmpty(documents)) {
            return Collections.emptyList();
        }
        List<VectorDocumentModel> models = new ArrayList<>();
        for (Document document : documents) {
            models.add(new VectorDocumentModel(document.getId(), document.getText(), document.getMetadata()));
        }
        return models;
    }

    private static FilterExpressionBuilder.Op getFilter(Map<String, String> filters) {
        if (filters == null) {
            return null;
        }
        FilterExpressionBuilder b = new FilterExpressionBuilder();
        FilterExpressionBuilder.Op filter = null;
        for (Map.Entry<String, String> entry : filters.entrySet()) {
            if (filter == null) {
                filter = b.eq(entry.getKey(), entry.getValue());
            } else {
                filter = b.and(filter, b.eq(entry.getKey(), entry.getValue()));
            }
        }
        return filter;
    }

    @Override
    public void delete(DeleteRequest request) {
        List<String> idsToDelete;
        Set<String> ids = request.getIds();
        if (CollectionUtils.isNotEmpty(ids)) {
            idsToDelete = new ArrayList<>(ids);
        } else {
            Map<String, String> params = request.getParams();
            SimilaritySearchRequest.SimilaritySearchRequestBuilder similaritySearchRequestBuilder = SimilaritySearchRequest.builder();
            params.forEach(similaritySearchRequestBuilder::withFilter);
            similaritySearchRequestBuilder.withQuery("delete");
            similaritySearchRequestBuilder.withTopK(1);
            similaritySearchRequestBuilder.withSimilarityThreshold(0.0);
            List<VectorDocumentModel> existingDocuments = similaritySearch(similaritySearchRequestBuilder.build());
            idsToDelete = existingDocuments.stream()
                    .map(VectorDocumentModel::id)
                    .toList();
        }
        if (CollectionUtils.isNotEmpty(idsToDelete)) {
            vectorStore.delete(idsToDelete);
        }
    }

    @Override
    public void addDocument(List<VectorDocumentModel> models) {
        List<Document> documents = models.stream()
                .map(model -> new Document(model.text(), model.meta()))
                .toList();
        vectorStore.add(documents);
    }
}
