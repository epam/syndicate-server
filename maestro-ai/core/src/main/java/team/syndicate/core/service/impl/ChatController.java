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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.IncomingEvent;
import team.syndicate.core.model.ProcessorRequest;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.model.TeamsEvent;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.processor.IChatProcessor;
import team.syndicate.core.service.IChatController;
import team.syndicate.core.service.IEventRequestMapper;
import team.syndicate.core.service.notifier.IResponseNotifier;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatResponseUtils;
import team.syndicate.entity.db.user.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Author: Serhii Akhmetshin
 * Created: 04/07/2024
 */
@Service
public class ChatController implements IChatController {
    private static final Logger LOG = LoggerFactory.getLogger(ChatController.class);
    private final List<IEventRequestMapper> mappers;
    private final IResponseNotifier notifier;
    private final IssueDao issueDao;
    private final Map<ProcessorType, IChatProcessor> processorMap;

    @Autowired
    public ChatController(List<IEventRequestMapper> mappers, List<IChatProcessor> processors, IResponseNotifier notifier,
                          IssueDao issueDao) {
        this.mappers = mappers;
        this.notifier = notifier;
        this.issueDao = issueDao;
        this.processorMap = new HashMap<>();
        for (IChatProcessor processor : processors) {
            processorMap.put(processor.getType(), processor);
        }
        LOG.info("ChatController initialized with processors: {}", processorMap.keySet());
    }

    @Override
    public void processActivity(IncomingEvent activity) {
        IEventRequestMapper mapper = mappers.stream()
                .filter(m -> m.supports(activity))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No suitable IEventRequestMapper found for event type: " + activity.getType()));
        ProcessorRequest processorRequest = mapper.getRequest(activity);
        ChatRequest request = processorRequest.getChatRequest();
        ChatType chatType = request.getChatType();
        LOG.info("Chat request prepared with type: {} and chatType: {}", processorRequest.getType(), chatType);
        if (processorRequest.getSkipProcessingResult() != null && processorRequest.getSkipProcessingResult().isSkip()) {
            LOG.warn("Skipping processing: {}", processorRequest.getSkipProcessingResult().getReason());
            return;
        }
        if (processorRequest.isOutdateUpdateActivity() && activity instanceof TeamsEvent){
            invalidateActivity((TeamsEvent) activity);
            return;
        }
        if (processorRequest.getIssue() != null) {
            issueDao.markIssueProcessing(processorRequest.getIssue().getId());
        }
        ChatResponse response;
        try {
            IChatProcessor processor = processorMap.get(processorRequest.getType());
            if (processor == null) {
                LOG.error("No processor found for type: {}", processorRequest.getType());
                response = ChatResponseUtils.botMessage("Failed to process request", activity.getType());
            } else {
                LOG.trace("Dispatching to processor: {}", processor.getClass().getSimpleName());
                response = processor.process(request);
            }
            if (processorRequest.getType().isNeedResponse()) {
                LOG.trace("Sending response via notifier for type: {}", processorRequest.getType());
                if (response == null) {
                    LOG.error("Response can't be null for processors with 'needResponse'");
                    throw new IllegalStateException("Request type does not match response type");
                }
                if (request.getChatType() != response.getChatType()) {
                    LOG.warn("Request type {} does not match response type {}, adjusting response type", request.getType(), response.getChatType());
                    throw new IllegalStateException("Request type does not match response type");
                }
                notifier.send(request, response);
            } else {
                LOG.trace("No response needed for type: {}", processorRequest.getType());
            }
        } finally {
            if (processorRequest.getIssue() != null) {
                issueDao.markIssueNotProcessing(processorRequest.getIssue().getId());
            }
        }
    }

    private void invalidateActivity(TeamsEvent event) {
        ChatRequest source = new ChatRequest();
        source.setId(event.getId());
        source.setUpdateEvent(true);
        source.setActivity(event.getActivity());
        notifier.send(source, TeamsResponse.botMessageWithTemplate("",
                Map.of(), AiConstants.Templates.TeamsV2.INVALID_ACTIVITY_TEMPLATE));
    }
}
