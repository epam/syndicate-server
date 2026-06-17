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
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.azure.openai.AzureOpenAiChatModel;
import org.springframework.ai.azure.openai.AzureOpenAiChatOptions;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.Media;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import team.syndicate.core.model.Chunk;
import team.syndicate.core.model.RagContextSetting;
import team.syndicate.core.model.RagContextUpdateRequest;
import team.syndicate.core.model.RagContextUpdateResponse;
import team.syndicate.core.model.RagImageData;
import team.syndicate.core.service.IChunkProcessor;
import team.syndicate.core.vector.model.VectorDocumentModel;
import team.syndicate.core.vector.service.IVectorService;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 31/03/2025
 */
@Service
public class HierarchicalContextProcessor implements IChunkProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(HierarchicalContextProcessor.class);
    private static final SystemMessage IMAGE_SYSTEM_MESSAGE = new SystemMessage("Provide full detailed description of the provided " +
            "image. You description will be used for rag context data");
    private static final SystemMessage SUMMARY_SYSTEM_MESSAGE = new SystemMessage("Provide up to 3 paragraph summary for following text.");
    private final IVectorService vectorService;
    private final AzureOpenAiChatModel chatModel;
    private final AzureOpenAiChatOptions imageOption;
    private final AzureOpenAiChatOptions summaryOption;

    @Autowired
    public HierarchicalContextProcessor(IVectorService vectorService,
                                        AzureOpenAiChatModel chatModel,
                                        @Value("${spring.ai.azure.openai.chat.options.image-deployment}") String deploymentImageRecognition,
                                        @Value("${spring.ai.azure.openai.chat.options.summarization-deployment}") String deploymentForSummarization) {
        this.vectorService = vectorService;
        this.chatModel = chatModel;
        this.imageOption = AzureOpenAiChatOptions.builder()
                .deploymentName(deploymentImageRecognition)
                .build();
        this.summaryOption = AzureOpenAiChatOptions.builder()
                .deploymentName(deploymentForSummarization)
                .build();
    }

    @Override
    public void update(RagContextUpdateResponse responseToFill, RagContextUpdateRequest request) {
        List<String> failed = responseToFill.getFailed().computeIfAbsent(request.link(), k -> new ArrayList<>());
        List<Chunk> chunks = splitHtmlRecursively(
                failed,
                request.pageContent(),
                sanitizeName(request.pageName()),
                request.attachments(),
                false);
        List<String> strings = responseToFill.getSuccess().computeIfAbsent(request.link(), k -> new ArrayList<>());
        List<VectorDocumentModel> vectorDocumentModels = chunks.stream()
                .peek(c -> strings.add(c.name()))
                .map(c -> new VectorDocumentModel(null, c.content(), Map.of("name", c.name(),
                        "parent", c.parent())))
                .toList();
        try {
            vectorService.addDocument(vectorDocumentModels);
        } catch (Exception ex) {
            LOG.error("Failed to batch save chunk data in vector store. Trying to save one-by-one", ex);
            for (VectorDocumentModel vectorDocumentModel : vectorDocumentModels) {
                try {
                    vectorService.addDocument(List.of(vectorDocumentModel));
                } catch (Exception ex2) {
                    LOG.error("Failed to save chunk {} in vector store.", vectorDocumentModel.meta(), ex2);
                    failed.add(vectorDocumentModel.id());
                }
            }
        }
    }

    @Override
    public RagContextSetting.RagContextMode getMode() {
        return RagContextSetting.RagContextMode.HIERARCHICAL_CONTEXT;
    }


    private List<Chunk> splitHtmlRecursively(List<String> failed, String html, String hierarchy, Map<String, RagImageData> attachments, boolean rootExists) {
        List<Chunk> results = new ArrayList<>();
        try {
            Document doc = Jsoup.parse(html);

            String headingTag = detectHeadingTag(doc);
            if (headingTag == null) {
                String name = hierarchy.isEmpty()
                        ? "root" // no heading found
                        : sanitizeName(hierarchy);
                String content = doc.body().text();
                results.add(new Chunk(name, content, "root"));
                LOG.info("Added root chunk {}", name);
                return results;
            }
            Elements headings = doc.select(headingTag);
            for (Element currentHeading : headings) {
                String currentHeadingText = currentHeading.text();
                String currentNamePart = headingTag + sanitizeName(currentHeadingText);
                Element contentBlock = getBlockContent(attachments, currentHeading, headingTag);
                boolean hasNestedHeadings = detectNextLevel(contentBlock, headingTag);
                String newHierarchy = hierarchy.isEmpty()
                        ? currentNamePart
                        : (hierarchy + currentNamePart);

                if (!hasNestedHeadings) {
                    // No nested headings => content is final
                    String chunkName = sanitizeName(newHierarchy);
                    String chunkContent = contentBlock.text();
                    results.add(new Chunk(chunkName, chunkContent, !rootExists ? "root" : hierarchy));
                    LOG.info("Added final chunk {}", chunkName);
                } else {
                    // Has nested headings => create a summary for this chunk, then recurse for deeper headings
                    String summary = generateSummary(contentBlock.text());
                    String chunkName = sanitizeName(newHierarchy);
                    results.add(new Chunk(chunkName, summary, !rootExists ? "root" : hierarchy));
                    LOG.info("Added chunk with childs {}", chunkName);

                    String deeperHtml = contentBlock.html(); // content as HTML for deeper parse
                    List<Chunk> deeperChunks = splitHtmlRecursively(failed, deeperHtml, newHierarchy, attachments, true);
                    results.addAll(deeperChunks);
                }
            }
        } catch (Exception ex) {
            failed.add(hierarchy);
            LOG.error("Error in child processing. Hierarchy {}", hierarchy, ex);
        }
        return results;
    }

    private String detectHeadingTag(Document doc) {
        for (int level = 1; level <= 5; level++) {
            Elements headings = doc.select("h" + level);
            if (!headings.isEmpty()) {
                return "h" + level;
            }
        }
        return null;
    }

    private Element getBlockContent(Map<String, RagImageData> attachments, Element currentHeading, String headingTag) {
        Element wrapper = new Element("div");
        for (Element sibling = currentHeading.nextElementSibling();
             sibling != null;
             sibling = sibling.nextElementSibling()) {
            if (sibling.tagName().equalsIgnoreCase(headingTag)) {
                break;
            }
            wrapper.appendChild(sibling.clone());
        }
        for (Element imageTag : wrapper.select("ac\\:image")) {
            Element attachment = imageTag.selectFirst("ri\\:attachment");
            if (attachment != null) {
                String filename = attachment.attr("ri:filename");
                String imageDesc = getImageDescription(attachments, filename);
                imageTag.after(imageDesc);
                imageTag.remove();
            }
        }

        return wrapper;
    }

    private boolean detectNextLevel(Element contentBlock, String headingTag) {
        int currentLevel = Integer.parseInt(headingTag.substring(1)); // e.g. "h1" -> 1
        for (int level = currentLevel + 1; level <= 5; level++) {
            if (!contentBlock.select("h" + level).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private String sanitizeName(String text) {
        return text.replaceAll("[^a-zA-Z0-9]", "");
    }

    private String generateSummary(String text) {
        ChatResponse call = chatModel.call(new Prompt(List.of(SUMMARY_SYSTEM_MESSAGE,
                new UserMessage(text)), summaryOption));
        return call.getResult().getOutput().getText();
    }

    private String getImageDescription(Map<String, RagImageData> images, String filename) {
        RagImageData data = images.get(filename);
        if (data == null) {
            return "";
        }
        String text = data.getDescription();
        if (text == null) {
            Resource image = new InputStreamResource(new ByteArrayInputStream(data.getContent()));
            Message userMessage = new UserMessage("Here is an image",
                    List.of(new Media(MimeTypeUtils.parseMimeType(data.getType()), image)));
            ChatResponse call = chatModel.call(new Prompt(List.of(IMAGE_SYSTEM_MESSAGE, userMessage), imageOption));
            text = call.getResult().getOutput().getText();
            data.setDescription(text);
        }

        return text;
    }
}
