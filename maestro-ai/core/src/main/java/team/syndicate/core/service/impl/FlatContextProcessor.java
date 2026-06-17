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

package team.syndicate.core.service.impl;

import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.Chunk;
import team.syndicate.core.model.RagContextSetting;
import team.syndicate.core.model.RagContextUpdateRequest;
import team.syndicate.core.model.RagContextUpdateResponse;
import team.syndicate.core.service.IChunkProcessor;
import team.syndicate.core.vector.model.VectorDocumentModel;
import team.syndicate.core.vector.request.DeleteRequest;
import team.syndicate.core.vector.service.IVectorService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Serhii Akhmetshin
 * Created: 31/03/2025
 */
@Service
public class FlatContextProcessor implements IChunkProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(FlatContextProcessor.class);
    private final IVectorService vectorService;

    @Autowired
    public FlatContextProcessor(IVectorService vectorService) {
        this.vectorService = vectorService;
    }

    @Override
    public void update(RagContextUpdateResponse responseToFill, RagContextUpdateRequest request) {
        String link = request.link();
        List<Chunk> chunks = getChunks(request.pageContent());
        List<String> successTitles = responseToFill.getSuccess().computeIfAbsent(link, (k) -> new ArrayList<>());
        List<String> failTitles = responseToFill.getFailed().computeIfAbsent(link, (k) -> new ArrayList<>());
        if (chunks.isEmpty()) {
            LOG.warn("Failed to update {} {}. No chunks found", request.space(), request.pageName());
            failTitles.add("Not found");
        }
        for (Chunk chunk : chunks) {
            try {
                updateFile(chunk.content(), request.space() + "_" + request.pageName() + "_" + chunk.name());
                successTitles.add(chunk.name());
            } catch (Exception ex) {
                LOG.error("Failed to process context data for {} {} {}", request.space(), request.pageName(), chunk.name(), ex);
                failTitles.add(chunk.name());
            }
        }
    }

    @Override
    public RagContextSetting.RagContextMode getMode() {
        return RagContextSetting.RagContextMode.FLAT_CONTEXT;
    }


    private List<Chunk> getChunks(String pageContent) {
        String h = pageContent.contains("<h3>") ? "h3" : "h2";
        List<Chunk> chunks = new ArrayList<>();
        Pattern pattern = Pattern.compile("(?s)<" + h + ">(.*?)</" + h + ">(.*?)(?=<" + h + ">|$)");
        Matcher matcher = pattern.matcher(pageContent);

        while (matcher.find()) {
            String title = matcher.group(1).trim();
            title = Jsoup.parse(title).text().trim();
            String entireChunk = "<" + h + ">" + title + "</" + h + ">" + matcher.group(2);
            entireChunk = Jsoup.parse(entireChunk).text().trim();
            chunks.add(new Chunk(title, entireChunk, "root"));
        }
        return chunks;
    }

    private void updateFile(String fileContent, String key) {
        key = String.valueOf(key.hashCode());
        DeleteRequest deleteRequest = DeleteRequest.builder()
                .deleteByFilters()
                .withFilter("name", key)
                .build();
        vectorService.delete(deleteRequest);
        vectorService.addDocument(Collections.singletonList(
                new VectorDocumentModel(null, fileContent, Map.of("name", key))));
    }
}
