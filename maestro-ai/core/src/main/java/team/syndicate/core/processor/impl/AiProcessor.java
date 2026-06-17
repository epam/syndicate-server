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

package team.syndicate.core.processor.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.azure.openai.AzureOpenAiChatModel;
import org.springframework.ai.azure.openai.AzureOpenAiChatOptions;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Service;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.EmailResponse;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.model.SupportedLanguage;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.processor.IAiProcessor;
import team.syndicate.core.processor.ICreateIssueProcessor;
import team.syndicate.core.service.IChatContextHolder;
import team.syndicate.core.service.IChatContextProvider;
import team.syndicate.core.service.IInMemoryContextHandler;
import team.syndicate.core.service.ILocalTeamsTemplateRenderingEngine;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatDialogContext;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.core.utils.UserContext;
import team.syndicate.core.wraper.ChatSupportedHandlerWrapper;
import team.syndicate.integration.processor.IChatSupportedProcessor;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.JsonUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;


/**
 * @author Serhii Akhmetshin
 * Created: 20/05/2024
 */
@Service
public class AiProcessor implements IAiProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(AiProcessor.class);
    private static final TypeReference<Map<String, String>> MAP_TYPE_REFERENCE = new TypeReference<>() {
    };
    private final AzureOpenAiChatOptions defaultOptions;
    private final AzureOpenAiChatModel chatClient;
    private final String remainder;
    private final String systemMessage;
    private final String userMessage;
    private final String validateMessage;
    private final String botName;
    private final ISettingService service;
    private final IChatContextProvider provider;
    private final List<IChatSupportedProcessor> processors;
    private final IChatContextHolder chatContextHolder;
    private final IInMemoryContextHandler activityHandler;
    private final ChannelDao channelDao;
    private final String defaultDeployment;
    private final ICreateIssueProcessor createIssueProcessor;

    @Autowired
    public AiProcessor(AzureOpenAiChatModel chatClient,
                       @Value("${ms.teams.bot.name}") String botName,
                       ISettingService service,
                       IChatContextHolder chatContextHolder,
                       IInMemoryContextHandler activityHandler,
                       List<IChatSupportedProcessor> processors,
                       IChatContextProvider provider,
                       ILocalTeamsTemplateRenderingEngine templateEngine,
                       ChannelDao channelDao,
                       @Value("${spring.ai.azure.openai.chat.options.tool.calling.deployment}") String defaultDeployment, ICreateIssueProcessor createIssueProcessor) {
        this.botName = botName;
        this.service = service;
        this.activityHandler = activityHandler;
        this.chatContextHolder = chatContextHolder;
        this.chatClient = chatClient;
        this.processors = processors;
        this.provider = provider;
        this.defaultOptions = AzureOpenAiChatOptions.builder()
                .deploymentName(defaultDeployment)
                .build();
        this.channelDao = channelDao;
        this.remainder = AiConstants.TEAMS_REMINDER_TEMPLATE.formatted(botName, botName, botName);
        this.defaultDeployment = defaultDeployment;
        this.createIssueProcessor = createIssueProcessor;
        Optional<Boolean> supportMode = service.getValue(SettingConstants.SUPPORT_MODE);
        boolean supportModeEnable = supportMode.isPresent() && supportMode.get();
        if (supportModeEnable) {
            this.systemMessage = templateEngine.loadTemplate(AiConstants.Templates.Teams.SYSTEM_TEMPLATE_SUPPORT);
        } else {
            this.systemMessage = templateEngine.loadTemplate(AiConstants.Templates.Teams.SYSTEM_TEMPLATE);
        }
        this.userMessage = templateEngine.loadTemplate(AiConstants.Templates.Teams.USER_TEMPLATE);
        this.validateMessage = templateEngine.loadTemplate(AiConstants.Templates.Teams.VALIDATE_TEMPLATE);
    }

    @Override
    public ChatResponse process(ChatRequest request) {
        LOG.info("Processing request in AI processor");
        String message = request.getMessage();
        String email = request.getRequester().getEmail();
        String name = request.getRequester().getName();
        try {
            activityHandler.addRequest(email, request);
            checkRequest(request);
            if (request.getType() == ChatRequest.Type.NOT_RELATED) {
                LOG.trace("Request is not related to platform");
                String text = "It seems that this question is not related to the task you are working on, the course, or any other topics related to the course or the learning platform. \n" +
                        "\n" +
                        "Sorry, I am not allowed to answer such questions";
                String escapedText = StringEscapeUtils.escapeJava(text);
                Map<String, Object> dataForTemplate = Map.of("response", escapedText,
                        "remainder", remainder);
                return TeamsResponse.botMessageWithTemplate(escapedText, dataForTemplate, AiConstants.Templates.Teams.AI_BOT_RESPONSE);

            }
//            ChatDialogContext chatDialogContext = getContext(email);
//            List<Message> messagesHistory = chatDialogContext.getChatHistory();
//            Prompt prompt = getPrompt(message, chatDialogContext, messagesHistory);
            LOG.trace("Executing llm request");
//            org.springframework.ai.chat.model.ChatResponse response = chatClient.call(prompt);
//            replaceUserMessage(message, messagesHistory);
//            List<Generation> results = response.getResults();
//            for (Generation result : results) {
//                messagesHistory.add(result.getOutput());
//            }
//            String aiResponse = response.getResult().getOutput().getText();
//            String escapedText = StringEscapeUtils.escapeJava(aiResponse);
//            Map<String, Object> dataForTemplate = Map.of("response", escapedText,
//                    "remainder", remainder);
//            return new ChatResponse(escapedText, dataForTemplate, "/msteams/ai_bot_response.json", ChatType.BOT_MESSAGE);

            return createIssueProcessor.process(request);

        } catch (Exception ex) {
            String error = "Error during request processing";
            LOG.error(error, ex);
            Map<String, Object> dataForTemplate = Map.of("description", botName,
                    "response", error, "remainder", "");
            return request.getChatType() == ChatType.BOT_MESSAGE
                    ? TeamsResponse.botMessageWithTemplate(error, dataForTemplate, AiConstants.Templates.Teams.AI_BOT_RESPONSE)
                    : EmailResponse.botMessageWithTemplate(error, dataForTemplate,
                    ChatType.EMAIL.getHolder().defaultTemplate());
        } finally {
            activityHandler.releaseRequest(name);
        }
    }

    @Override
    public ProcessorType getType() {
        return ProcessorType.AI;
    }

    private void checkRequest(ChatRequest request) throws ExecutionException {
        LOG.trace("Validating user request");
        Optional<Boolean> supportMode = service.getValue(SettingConstants.SUPPORT_MODE);
        boolean supportModeEnable = supportMode.isPresent() && supportMode.get();
        if (supportModeEnable) {
            if (request.getChatType() != ChatType.EMAIL) {
                String sourceChannelId = ChatUtils.extractChannelId(request.getActivity());
                Optional<Channel> supportChannel = channelDao.findById(sourceChannelId);
                boolean isSupportChannel = supportChannel.isPresent();
                if (isSupportChannel) {
                    LOG.trace("Request is from support channel");
                    request.setType(ChatRequest.Type.NORMAL);
                    request.setLangCode(SupportedLanguage.ENGLISH);
                    return;
                }
            }
        }
        String message = request.getMessage();
        ChatDialogContext context = getContext(request.getRequester().getEmail());
        Prompt prompt = getValidationPrompt(message, new ArrayList<>(context.getChatHistory()));
        org.springframework.ai.chat.model.ChatResponse response = chatClient.call(prompt);
        String aiResponse = response.getResult().getOutput().getText();
        Map<String, String> resMap = JsonUtils.parseJson(aiResponse, MAP_TYPE_REFERENCE);
        String priority = resMap.getOrDefault("priority", ChatRequest.Type.NORMAL.getFrom());
        String language = resMap.getOrDefault("language", SupportedLanguage.ENGLISH.getCode());
        request.setType(ChatRequest.Type.resolve(priority));
        request.setLangCode(SupportedLanguage.resolveByCode(language));
    }

    private Prompt getPrompt(String message, ChatDialogContext chatDialogContext, List<Message> messagesHistory) {
        PromptTemplate userTemplate = new PromptTemplate(userMessage);
        userTemplate.add("question", message);
        String documents;
        Optional<Boolean> maintenance = service.getValue(SettingConstants.MAINTENANCE_ENABLED);
        if (maintenance.isPresent() && maintenance.get()) {
            documents = "All platform is under maintenance. This can be a reason for different problems.";
        } else {
            documents = "";
        }
        userTemplate.add("document", documents);
        Message userTemplateMessage = userTemplate.createMessage();
        messagesHistory.add(userTemplateMessage);
        return new Prompt(messagesHistory, chatDialogContext.getAiChatOptions());
    }

    private Prompt getValidationPrompt(String message, List<Message> messagesHistory) {
        List<Message> filteredHistory = messagesHistory.stream()
                .filter(msg -> msg.getMessageType() != MessageType.SYSTEM)
                .collect(Collectors.toList());
        PromptTemplate userTemplate = new PromptTemplate(validateMessage);
        userTemplate.add("question", message);
        Message userTemplateMessage = userTemplate.createMessage();
        filteredHistory.add(userTemplateMessage);
        return new Prompt(filteredHistory, defaultOptions);
    }

    private ChatDialogContext getContext(String email) throws ExecutionException {
        return chatContextHolder.get(email,
                () -> {
                    UserContext userContext = provider.getContext(email);
                    AzureOpenAiChatOptions chatOptions = AzureOpenAiChatOptions.builder()
                            .functionCallbacks(wrapUserCallbacks(email))
                            .deploymentName(defaultDeployment)
                            .build();
                    ChatDialogContext context = new ChatDialogContext(userContext, chatOptions);
                    PromptTemplate systemTemplate = new PromptTemplate(systemMessage);
                    systemTemplate.add("context", JsonUtils.convertToJson(userContext));
                    context.getChatHistory().add(new SystemMessage(systemTemplate.render()));
                    return context;
                });
    }

    private void replaceUserMessage(String message, List<Message> messagesHistory) {
        Optional<Boolean> value = service.getValue(SettingConstants.SUPPORT_MODE);
        if (value.isPresent() && value.get()) {
            return;
        }
        messagesHistory.removeLast();
        PromptTemplate userTemplate = new PromptTemplate(userMessage);
        userTemplate.add("question", message);
        userTemplate.add("document", "");
        messagesHistory.add(userTemplate.createMessage());
    }

    private List<FunctionCallback> wrapUserCallbacks(String email) {
        Optional<Boolean> supportMode = service.getValue(SettingConstants.SUPPORT_MODE);
        boolean supportModeEnable = supportMode.isPresent() && supportMode.get();
        return processors.stream()
                .filter(p -> (supportModeEnable && p.isSupportHandler()) || (!supportModeEnable && !p.isSupportHandler()))
                .map(p -> resolveCallback(p, email))
                .collect(Collectors.toList());
    }

    private FunctionCallback resolveCallback(IChatSupportedProcessor chatSupportedProcessor,
                                             String email) {
        String functionName = extractFunctionName(chatSupportedProcessor);
        return FunctionCallback.builder()
                .function(functionName, new ChatSupportedHandlerWrapper(chatSupportedProcessor, email))
                .inputType(chatSupportedProcessor.getRequestClass())
                .description(extractFunctionDescription(chatSupportedProcessor))
                .build();
    }

    private String extractFunctionDescription(IChatSupportedProcessor chatSupportedProcessor) {
        Class<?> objClass = chatSupportedProcessor.getClass();
        if (objClass.isAnnotationPresent(Description.class)) {
            Description description = objClass.getAnnotation(Description.class);
            return description.value();
        } else {
            throw new IllegalStateException("Found chat processor without description. " +
                    "Incorrect processor: " + objClass.getSimpleName());
        }
    }

    private String extractFunctionName(IChatSupportedProcessor chatSupportedProcessor) {
        return chatSupportedProcessor.getClass().getSimpleName();
    }
}
