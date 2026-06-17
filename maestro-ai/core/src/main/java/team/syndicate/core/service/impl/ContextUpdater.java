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

import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.model.conf.Content;
import team.syndicate.core.model.RagContextSetting;
import team.syndicate.core.model.RagContextUpdateRequest;
import team.syndicate.core.model.RagContextUpdateResponse;
import team.syndicate.core.model.RagImageData;
import team.syndicate.core.service.IChunkProcessor;
import team.syndicate.core.service.IContextUpdater;
import team.syndicate.core.vector.service.IVectorService;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 31/03/2025
 */
@Service
public class ContextUpdater implements IContextUpdater {
    private static final TypeReference<RagContextSetting> RAG_CONTEXT_REFERENCE = new TypeReference<>() {
    };

    private final IVectorService vectorStore;
    private final ConfluenceApiClient confluenceApiClient;
    private final ISettingService settingService;
    private final Map<RagContextSetting.RagContextMode, IChunkProcessor> chunkProcessorMap = new HashMap<>();

    @Autowired
    public ContextUpdater(IVectorService vectorStore, ConfluenceApiClient confluenceApiClient,
                          ISettingService settingService, List<IChunkProcessor> chunkProcessors) {
        this.vectorStore = vectorStore;
        this.confluenceApiClient = confluenceApiClient;
        this.settingService = settingService;
        for (IChunkProcessor chunkProcessor : chunkProcessors) {
            IChunkProcessor existing = chunkProcessorMap.put(chunkProcessor.getMode(), chunkProcessor);
            if (existing != null) {
                throw new RuntimeException("Found more then one processor for mode " + chunkProcessor.getMode().name());
            }
        }
    }

    @Override
    public RagContextUpdateResponse update(List<String> linksToUpdate) throws IOException, InterruptedException {
        RagContextUpdateResponse response = new RagContextUpdateResponse();
        Optional<RagContextSetting> contextSetting = settingService.getValue(SettingConstants.RAG_CONTEXT_CONFIGURATION, RAG_CONTEXT_REFERENCE);
        RagContextSetting ragContextSetting = contextSetting.orElseThrow(() -> new RuntimeException("Rag context setting is not configured"));
        if (ragContextSetting.getOldDocumentPolicy() == RagContextSetting.RagOldDocumentPolicy.DROP_OLD_ON_UPDATE) {
            vectorStore.dropAllByPrefix();
        }
        vectorStore.recreateIndex();
        IChunkProcessor processor = chunkProcessorMap.get(ragContextSetting.getContextMode());
        if (processor == null) {
            throw new RuntimeException("Failed to find processor for mode " + ragContextSetting.getContextMode().name());
        }
        for (String link : linksToUpdate) {
            String[] linkParts = link.split("/");
            String space = linkParts[linkParts.length - 2];
            String pageName = linkParts[linkParts.length - 1].replace("+", " ");
            String pageId = confluenceApiClient.getPageId(pageName, space);
            Content content = confluenceApiClient.getPageContent(pageId);
            String pageContent = content.getBody().getStorage().getValue();
            RagContextUpdateRequest request = new RagContextUpdateRequest(
                    link,
                    space,
                    pageName,
                    pageId,
                    pageContent,
                    prepareAttachments(pageId));
            processor.update(response, request);
        }
        return response;
    }

    private Map<String, RagImageData> prepareAttachments(String pageId) throws IOException, InterruptedException {
        List<Content> attachments = confluenceApiClient.getAttachments(pageId);
        Map<String, RagImageData> attachmentsMap = new HashMap<>();
        for (Content attachment : attachments) {
            if (attachment.getExtensions() != null && attachment.getExtensions().getMediaType().contains("image")) {
                attachmentsMap.put(attachment.getTitle(), new RagImageData(attachment.getLinks().getDownload(), attachment.getTitle(), confluenceApiClient.downloadAttachment(attachment),
                        attachment.getExtensions().getMediaType(), null));
            }
        }
        return attachmentsMap;
    }

}
