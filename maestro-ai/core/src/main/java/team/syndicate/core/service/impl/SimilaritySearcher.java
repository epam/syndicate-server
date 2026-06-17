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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.azure.openai.AzureOpenAiChatModel;
import org.springframework.ai.azure.openai.AzureOpenAiChatOptions;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.RagContextSetting;
import team.syndicate.core.service.ILocalTeamsTemplateRenderingEngine;
import team.syndicate.core.service.ISimilaritySearcher;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.vector.model.VectorDocumentModel;
import team.syndicate.core.vector.request.SimilaritySearchRequest;
import team.syndicate.core.vector.service.IVectorService;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 31/03/2025
 */
@Service
public class SimilaritySearcher implements ISimilaritySearcher {
    private static final Logger LOG = LoggerFactory.getLogger(SimilaritySearcher.class);
    private static final TypeReference<RagContextSetting> RAG_CONTEXT_REFERENCE = new TypeReference<>() {
    };
    private final IVectorService vectorService;
    private final ISettingService settingService;
    private final AzureOpenAiChatModel chatModel;
    private final AzureOpenAiChatOptions options;
    private final String systemTemplate;

    @Autowired
    public SimilaritySearcher(IVectorService vectorService, ISettingService settingService,
                              AzureOpenAiChatModel azureOpenAiChatModel, ILocalTeamsTemplateRenderingEngine templateEngine,
                              @Value("${spring.ai.azure.openai.chat.options.reranked-deployment}") String rerankedDeployment) {
        this.vectorService = vectorService;
        this.systemTemplate = templateEngine.loadTemplate(AiConstants.Templates.Teams.SYSTEM_TEMPLATE_RERANK);
        this.settingService = settingService;
        this.chatModel = azureOpenAiChatModel;
        this.options = AzureOpenAiChatOptions.builder()
                .deploymentName(rerankedDeployment)
                .build();
    }

    @Override
    public List<VectorDocumentModel> findFor(String text) {
        Optional<RagContextSetting> contextSetting = settingService.getValue(SettingConstants.RAG_CONTEXT_CONFIGURATION, RAG_CONTEXT_REFERENCE);
        RagContextSetting ragContextSetting = contextSetting.orElseThrow(() -> new RuntimeException("Rag context setting is not configured"));
        RagContextSetting.RagContextMode contextMode = ragContextSetting.getContextMode();
        List<VectorDocumentModel> vectorDocumentModels;
        if (contextMode == RagContextSetting.RagContextMode.FLAT_CONTEXT) {
            vectorDocumentModels = vectorService.similaritySearch(SimilaritySearchRequest.builder()
                    .withQuery(text)
                    .withTopK(5)
                    .withSimilarityThreshold(0.7)
                    .build());
        } else {
            List<VectorDocumentModel> resultChunks = new ArrayList<>();
            findChunksHierarchically(resultChunks, text, "root");
            vectorDocumentModels = rerankChunks(resultChunks, text);
        }
        return vectorDocumentModels;
    }

    private List<VectorDocumentModel> rerankChunks(List<VectorDocumentModel> resultChunks, String text) {
        try {
            PromptTemplate system = new PromptTemplate(systemTemplate);
            system.add("question", text);
            system.add("chunks", resultChunks.stream()
                    .map(c -> c.meta().get("name") + "::\n" + c.text() + "\n\n")
                    .collect(Collectors.joining()));
            Message prompt = system.createMessage();
            ChatResponse call = chatModel.call(new Prompt(prompt, options));
            String result = call.getResult().getOutput().getText();
            Map<String, VectorDocumentModel> docsByName = resultChunks.stream()
                    .collect(Collectors.toMap(c -> (String) c.meta().get("name"), Function.identity()));
            List<VectorDocumentModel> rerankedChunks = new ArrayList<>();
            for (String name : result.split(",")) {
                String trim = name.trim();
                VectorDocumentModel vectorDocumentModel = docsByName.get(trim);
                if (vectorDocumentModel != null) {
                    rerankedChunks.add(vectorDocumentModel);
                } else {
                    LOG.warn("Failed to get chunk by name {}. Available chunks {}", trim,
                            docsByName.keySet().stream()
                                    .collect(Collectors.joining(",", "[", "]")));
                }
            }
            return rerankedChunks;
        } catch (Exception ex) {
            LOG.error("Failed to rerank chunks. Chunks will be used as is", ex);
            return resultChunks;
        }
    }

    private void findChunksHierarchically(List<VectorDocumentModel> resultChunks, String text, String parent) {
        List<VectorDocumentModel> vectorDocumentModels = vectorService.similaritySearch(SimilaritySearchRequest.builder()
                .withQuery(text)
                .withTopK(3)
                .withSimilarityThreshold(0.7)
                .withFilter("parent", parent)
                .build());
        resultChunks.addAll(vectorDocumentModels);
        for (VectorDocumentModel vectorDocumentModel : vectorDocumentModels) {
            findChunksHierarchically(resultChunks, text, (String) vectorDocumentModel.meta().get("name"));
        }
    }
}
