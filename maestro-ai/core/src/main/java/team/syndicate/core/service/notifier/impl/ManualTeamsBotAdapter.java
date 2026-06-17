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

package team.syndicate.core.service.notifier.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.bot.connector.authentication.MicrosoftAppCredentials;
import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.Attachment;
import com.microsoft.bot.schema.ChannelAccount;
import com.microsoft.bot.schema.ConversationAccount;
import com.microsoft.bot.schema.TextFormatTypes;
import io.maestro3.sdk.internal.util.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import team.syndicate.core.configuration.AiConfiguration;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.ResourceResponse;
import team.syndicate.core.model.SupportedLanguage;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.service.IFtlTeamsTemplateRenderingEngine;
import team.syndicate.core.service.ILocalTeamsTemplateRenderingEngine;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.utils.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class ManualTeamsBotAdapter implements ITeamsBotAdapter<TeamsResponse> {

    private static final Logger LOG = LoggerFactory.getLogger(ManualTeamsBotAdapter.class);
    // Get all TeamsV2 ftl template names
    private static final List<String> FTL_TEMPLATES = List.of(//todo load automaticaly
            AiConstants.Templates.TeamsV2.CLARIFICATION_TEMPLATE,
            AiConstants.Templates.TeamsV2.INVALID_ACTIVITY_TEMPLATE,
            AiConstants.Templates.TeamsV2.TASK_CLARIFICATION_TEMPLATE,
            AiConstants.Templates.TeamsV2.ISSUE_CLOSED,
            AiConstants.Templates.TeamsV2.DEFAULT_TEMPLATE,
            AiConstants.Templates.TeamsV2.SUCCESS_TEMPLATE,
            AiConstants.Templates.TeamsV2.COURSE_CLARIFICATION_TEMPLATE,
            AiConstants.Templates.TeamsV2.LLM_RESPONSE,
            AiConstants.Templates.TeamsV2.DIRECT_TO_SUPPORT,
            AiConstants.Templates.TeamsV2.YES_NO_CLARIFICATION_TEMPLATE
    );

    /**
     * Maximum number of retry attempts for any remote call.
     */
    private static final int MAX_RETRIES = 3;

    /**
     * Initial back‑off delay in milliseconds. Doubles on every subsequent retry.
     */
    private static final long INITIAL_BACKOFF_MS = 500L;
    private static final String MEDIA_TYPE_JSON = "application/json";

    private final MicrosoftAppCredentials credentials;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = ChatUtils.ACTIVITY_MAPPER;
    private final ILocalTeamsTemplateRenderingEngine templateEngine;
    private final IFtlTeamsTemplateRenderingEngine ftlTemplateEngine;
    private final String botName;
    private final String botId;
    private final String botTenantId;

    @Autowired
    public ManualTeamsBotAdapter(MicrosoftAppCredentials credentials,
                                 ILocalTeamsTemplateRenderingEngine templateEngine,
                                 IFtlTeamsTemplateRenderingEngine ftlTemplateEngine,
                                 @Value("${ms.teams.bot.name}") String botName,
                                 @Value("${ms.teams.bot.id}") String botId,
                                 @Value("${ms.teams.bot.tenant}") String botTenantId) {
        this.credentials = credentials;
        this.templateEngine = templateEngine;
        this.ftlTemplateEngine = ftlTemplateEngine;
        this.botName = botName;
        this.botId = botId;
        this.botTenantId = botTenantId;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(60))
                .build();
    }

    /**
     * Sends a chat message represented by {@link TeamsResponse} to the conversation contained in the
     * originating {@link ChatRequest}.
     *
     * <p>Supports template names, raw template content, or plain text messages,
     * honours an optional <em>channelId</em>, and
     * falls back to replying into the original request thread.</p>
     */

    @Override
    @Async(AiConfiguration.ASYNC_EXECUTOR)
    public void sendMessage(ChatRequest request, TeamsResponse response) {
        if (request == null) {
            LOG.error("ChatRequest cannot be null for sendMessage");
            throw new IllegalArgumentException("request must not be null");
        }
        if (response == null) {
            LOG.error("TeamsResponse cannot be null for sendMessage");
            throw new IllegalArgumentException("response must not be null");
        }

        try {
            LOG.info("Sending notification response for request {}", request.getId());
            Activity toSend;
            String renderedTemplate;

            if (StringUtils.isNotBlank(response.getTemplateName())) {
                LOG.trace("Preparing activity from template name {}", response.getTemplateName());
                renderedTemplate = getRenderedTemplate(request, response);
                toSend = prepareActivity(renderedTemplate);
            } else if (StringUtils.isNotBlank(response.getTemplateContent())) {
                LOG.trace("Preparing activity from template content");
                renderedTemplate = templateEngine.renderTemplate(response.getTemplateContent(), response.getPlaceholders());
                toSend = prepareActivity(renderedTemplate);
            } else {
                LOG.trace("Preparing text activity");
                renderedTemplate = response.getText();
                toSend = Activity.createMessageActivity();
                toSend.setType("message");
                toSend.setText(renderedTemplate);
                toSend.setTextFormat(TextFormatTypes.MARKDOWN);
            }

            if (request.isUpdateEvent()) {
                updateActivity(request, toSend);
                return;
            }

            if (StringUtils.isNotBlank(response.getChannelId())) {
                LOG.trace("Sending request to specified channel {}", response.getChannelId());
                toSend.setChannelId(response.getChannelId());
                toSend.setServiceUrl(response.getLink());
                ConversationAccount withConversation = new ConversationAccount(response.getChannelId());
                withConversation.setTenantId(botTenantId);
                toSend.setConversation(withConversation);
                toSend.setFrom(new ChannelAccount(botId, botName));
                createConversation(toSend, response.getLink(), response.getChannelId(), response.getCallbackHandler());
                return;
            }
            Activity activity = request.getActivity();
            if (activity == null) {
                LOG.error("Activity in ChatRequest cannot be null for sendMessage");
                throw new IllegalArgumentException("request.getActivity() must not be null");
            }
            String threadId = ChatUtils.extractThreadId(activity);
            publishToThread(request, toSend, threadId);
        } catch (Exception ex) {
            LOG.error("Failed to process activity", ex);
        }
    }

    private void updateActivity(ChatRequest request, Activity updated) {
        if (request == null || request.getActivity() == null) {
            LOG.error("ChatRequest/Activity cannot be null for updateActivity");
            throw new IllegalArgumentException("request.getActivity() must not be null");
        }

        String serviceUrl = request.getActivity().getServiceUrl();
        String conversationId = ChatUtils.extractThreadId(request.getActivity()); // твоя утилита
        String activityId = request.getActivity().getReplyToId();
        if (StringUtils.isBlank(activityId)) {
            activityId = request.getActivity().getId();
        }
        if (StringUtils.isBlank(activityId)) {
            throw new IllegalStateException("Cannot resolve activityId to update");
        }

        updated.setId(activityId);
        updated.setServiceUrl(serviceUrl);
        ConversationAccount conv = new ConversationAccount(conversationId);
        conv.setTenantId(botTenantId);
        updated.setConversation(conv);
        updated.setFrom(new ChannelAccount(botId, botName));

        String url = String.format("%s/v3/conversations/%s/activities/%s", serviceUrl, conversationId, activityId);
        LOG.info("Updating activity {} in conversation {}", activityId, conversationId);
        putJson(url, updated, ResourceResponse.class);
    }

    private String getRenderedTemplate(ChatRequest request, TeamsResponse response) {
        String renderedTemplate;
        Map<String, Object> placeholders = CollectionUtils.isEmpty(response.getPlaceholders())
                ? new HashMap<>()
                : new HashMap<>(response.getPlaceholders());
        placeholders.put("locale", request.getIssue() != null
                ? request.getIssue().getLangCode().getCode()
                : request.getLangCode() != null
                ? request.getLangCode().getCode()
                : SupportedLanguage.ENGLISH.getCode());


        if (FTL_TEMPLATES.contains(response.getTemplateName())) {
            renderedTemplate = ftlTemplateEngine.renderTemplate(response.getTemplateName(), placeholders);
        } else {
            String template = templateEngine.loadTemplate(response.getTemplateName());
            renderedTemplate = templateEngine.renderTemplate(template, placeholders);
        }
        return renderedTemplate;
    }

    /**
     * Publishes an activity to the thread contained in the supplied {@link ChatRequest}.
     *
     * <p>The {@link ChatRequest} is expected to carry a valid {@code serviceUrl} obtained from the incoming bot
     * invocation.</p>
     */
    @Override
    @Async(AiConfiguration.ASYNC_EXECUTOR)
    public void publishToThread(ChatRequest request, Activity activity, String threadId) {
        if (request == null) {
            LOG.error("ChatRequest cannot be null for publishToThread");
            throw new IllegalArgumentException("request must not be null");
        }
        publishToThread(request.getActivity().getServiceUrl(), activity, threadId);
    }

    /**
     * Publishes an activity to an existing conversation (thread).
     *
     * <p>{@code POST {serviceUrl}/v3/conversations/{conversationId}/activities}</p>
     */
    @Override
    @Async(AiConfiguration.ASYNC_EXECUTOR)
    public void publishToThread(String serviceUrl, Activity activity, String threadId) {
        if (activity == null) {
            LOG.error("Activity cannot be null for publishToThread");
            throw new IllegalArgumentException("activity must not be null");
        }
        String url = String.format("%s/v3/conversations/%s/activities", serviceUrl, threadId);
        LOG.info("Publishing activity to thread {} at {}", threadId, serviceUrl);
        postJson(url, activity, ResourceResponse.class);
    }

    /**
     * Download and send an image attachments as a new message with the images.
     */
    @Override
    @Async(AiConfiguration.ASYNC_EXECUTOR)
    public void downloadAndPublishImageAttachmentToThread(String activityId,
                                                          List<String> attachmentLinks,
                                                          String serviceUrl,
                                                          String threadId) {

        if (attachmentLinks == null || attachmentLinks.isEmpty()) {
            LOG.error("Attachment links missing for publishImageAttachmentToThread");
            throw new IllegalArgumentException("attachmentLinks must not be empty");
        }

        LOG.info("Publishing {} image attachment(s) to activity {} in thread {}", attachmentLinks.size(), activityId, threadId);

        Activity attachmentActivity = Activity.createMessageActivity();
        attachmentActivity.setType("message");

        for (String link : attachmentLinks) {
            Attachment attachment = new Attachment();
            String contentType = "image/png";
            attachment.setContentType(contentType);
            byte[] imageAttachmentData = getImageAttachmentData(link);
            attachment.setContentUrl(ChatUtils.convertImageToDataUrl(imageAttachmentData, contentType));
            attachmentActivity.getAttachments().add(attachment);
        }
        publishToThread(serviceUrl, attachmentActivity, threadId);
    }

    /**
     * Send an image attachments as a new message with the images.
     */
    @Override
    @Async(AiConfiguration.ASYNC_EXECUTOR)
    public void publishImageAttachmentToThread(String activityId,
                                               List<byte[]> attachments,
                                               String serviceUrl,
                                               String threadId) {

        if (attachments == null || attachments.isEmpty()) {
            LOG.error("Attachments missing for publishImageAttachmentToThread");
            throw new IllegalArgumentException("attachments must not be empty");
        }

        LOG.info("Publishing {} image attachment(s) to activity {} in thread {}", attachments.size(), activityId, threadId);

        Activity attachmentActivity = Activity.createMessageActivity();
        attachmentActivity.setType("message");

        for (byte[] imageAttachmentData : attachments) {
            Attachment attachment = new Attachment();
            String contentType = "image/png";
            attachment.setContentType(contentType);
            attachment.setContentUrl(ChatUtils.convertImageToDataUrl(imageAttachmentData, contentType));
            attachmentActivity.getAttachments().add(attachment);
        }
        publishToThread(serviceUrl, attachmentActivity, threadId);
    }

    /**
     * Fetches binary data for an image referenced by an accessible {@code attachmentLink}.
     */
    public byte[] getImageAttachmentData(String attachmentLink) {
        LOG.info("Downloading image attachment data from {}", attachmentLink);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(attachmentLink))
                .header("Authorization", "Bearer " + obtainAccessToken())
                .timeout(Duration.ofSeconds(60))
                .GET()
                .build();

        HttpResponse<byte[]> response = executeWithRetry(() -> doHttpRequest(request,
                HttpResponse.BodyHandlers.ofByteArray()), "download attachment");

        int status = response.statusCode();
        if (status >= 200 && status < 300) {
            LOG.info("Successfully downloaded attachment – {} bytes", response.body().length);
            return response.body();
        }
        LOG.error("Failed to download attachment – HTTP {}", status);
        throw new IllegalStateException("Unable to download attachment, HTTP " + status);
    }

    /**
     * Sends a private message to an individual user.
     *
     * <p>A new one‑to‑one conversation will be created via {@code POST /v3/conversations}. The returned
     * {@code conversationId} is then used to send the actual message.</p>
     */
    @Override
    @Async(AiConfiguration.ASYNC_EXECUTOR)
    public void privateMessage(String triggerId,
                               String template,
                               Map<String, Object> placeholders,
                               String serviceUrl,
                               String tenantId,
                               String targetId) {

        LOG.info("Sending private message to user {}", targetId);

        // Create conversation
        String createConversationUrl = String.format("%s/v3/conversations", serviceUrl);

        Object createConversationBody = Map.of(
                "bot", Map.of("id", triggerId),
                "isGroup", false,
                "tenantId", tenantId,
                "members", List.of(Map.of("id", targetId))
        );
        ResourceResponse createResponse = postJson(createConversationUrl, createConversationBody, ResourceResponse.class);
        if (createResponse == null || createResponse.getId() == null) {
            throw new IllegalStateException("Failed to create conversation: empty response from Teams API");
        }
        String conversationId = createResponse.getId();
        // Send message
        String templateObj = templateEngine.loadTemplate(template);
        String message = templateEngine.renderTemplate(templateObj, placeholders);
        String postUrl = String.format("%s/v3/conversations/%s/activities", serviceUrl, conversationId);
        postJson(postUrl, prepareActivity(message), ResourceResponse.class);
    }

    /**
     * Adapter type constant.
     */
    @Override
    public ChatType getAdapterType() {
        return ChatType.BOT_MESSAGE;
    }

    /**
     * Performs an HTTP POST with JSON content, applying retry policy.
     *
     * @param url           endpoint to call
     * @param body          body to serialize (will be sent as JSON)
     * @param responseClass expected response type (may be {@code Void.class})
     * @param <T>           mapped response type
     * @return deserialized response or {@code null} if {@code responseClass} is {@code Void.class}
     * or response body is empty
     */
    private <T> T postJson(String url, Object body, Class<T> responseClass) {
        try {
            String payload = mapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + obtainAccessToken())
                    .header("Content-Type", MEDIA_TYPE_JSON)
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = executeWithRetry(() -> doHttpRequest(request,
                    HttpResponse.BodyHandlers.ofString()), "POST " + url);
            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                if (responseClass == Void.class) {
                    return null;
                }
                if (StringUtils.isBlank(response.body())) {
                    return null;
                }
                return mapper.readValue(response.body(), responseClass);
            }
            LOG.error("HTTP {} while posting to {}: {}", status, url, response.body());
            throw new IllegalStateException("Unexpected HTTP status " + status + " when posting to " + url);
        } catch (JsonProcessingException e) {
            LOG.error("JSON processing error when posting to {}", url, e);
            throw new IllegalStateException("JSON error", e);
        } catch (Exception e) {
            LOG.error("Failed to POST to {}", url, e);
            throw new IllegalStateException("HTTP error", e);
        }
    }

    private <T> T putJson(String url, Object body, Class<T> responseClass) {
        try {
            String payload = mapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + obtainAccessToken())
                    .header("Content-Type", MEDIA_TYPE_JSON)
                    .PUT(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = executeWithRetry(() -> doHttpRequest(request,
                    HttpResponse.BodyHandlers.ofString()), "PUT " + url);

            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                if (responseClass == Void.class || StringUtils.isBlank(response.body())) {
                    return null;
                }
                return mapper.readValue(response.body(), responseClass);
            }
            LOG.error("HTTP {} while putting to {}: {}", status, url, response.body());
            throw new IllegalStateException("Unexpected HTTP status " + status + " when PUT " + url);
        } catch (JsonProcessingException e) {
            LOG.error("JSON processing error when PUT to {}", url, e);
            throw new IllegalStateException("JSON error", e);
        } catch (Exception e) {
            LOG.error("Failed to PUT to {}", url, e);
            throw new IllegalStateException("HTTP error", e);
        }
    }

    /**
     * Creates a new conversation in the given channel and posts the initial activity.
     * Pass request response to {@code responseConsumer}
     */
    private void createConversation(Activity activity, String serviceUrl, String channelId,
                                    Consumer<ResourceResponse> responseConsumer) {
        String createConversationUrl = String.format("%s/v3/conversations", serviceUrl);
        LOG.info("Creating new conversation in channel {} via {}", channelId, createConversationUrl);

        Map<String, Object> body = Map.of(
                // “isGroup=true” tells the connector we’re in a channel thread
                "isGroup", true,
                "channelData", Map.of(
                        "channel", Map.of("id", channelId),
                        "tenant", Map.of("id", activity.getConversation().getTenantId())
                ),
                "activity", activity
        );

        ResourceResponse response = postJson(createConversationUrl, body, ResourceResponse.class);
        if (response != null) {
            responseConsumer.accept(response);
        }
    }

    /**
     * Obtains an OAuth bearer token using the configured {@link MicrosoftAppCredentials} with retry/back‑off.
     */
    private String obtainAccessToken() {
        return executeWithRetry(() -> {
            try {
                LOG.trace("Fetching OAuth token from MicrosoftAppCredentials");
                String token = credentials.getToken().get();
                if (token == null || token.isBlank()) {
                    throw new IllegalStateException("Received empty token from credentials provider");
                }
                return token;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Could not fetch token: interrupted", e);
            } catch (Exception e) {
                throw new IllegalStateException("Could not fetch token", e);
            }
        }, "fetch OAuth token");
    }

    private <T> HttpResponse<T> doHttpRequest(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
        try {
            LOG.trace("Executing HTTP {} {}", request.method(), request.uri());
            return httpClient.send(request, handler);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("HTTP call interrupted", e);
        } catch (Exception e) {
            throw new IllegalStateException("HTTP call failed", e);
        }
    }

    /**
     * Executes the supplied {@link Supplier} with an exponential‑back‑off retry policy.
     *
     * <p>No external libraries are used in order to keep the dependency footprint minimal.</p>
     *
     * @param action               operation to perform
     * @param operationDescription human‑readable label used in the logs
     * @param <T>                  result type
     * @return result of {@code action}
     */
    private <T> T executeWithRetry(Supplier<T> action, String operationDescription) {
        long backoff = INITIAL_BACKOFF_MS;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                LOG.trace("Attempt {} of {} to {}", attempt, MAX_RETRIES, operationDescription);
                T result = action.get();
                if (attempt > 1) {
                    LOG.info("{} succeeded on attempt {}", operationDescription, attempt);
                }
                return result;
            } catch (Exception ex) {
                LOG.error("{} failed on attempt {} of {}: {}", operationDescription, attempt, MAX_RETRIES, ex.getMessage());
                if (attempt == MAX_RETRIES) {
                    throw ex;
                }
                try {
                    LOG.info("Backing off for {} ms before retrying {}", backoff, operationDescription);
                    Thread.sleep(backoff);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Retry interrupted", ie);
                }
                backoff *= 2; // exponential back‑off
            }
        }
        throw new IllegalStateException("Should not reach here");
    }

    private Activity prepareActivity(String body) {
        try {
            return ChatUtils.ACTIVITY_MAPPER.readValue(body, Activity.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
