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

package team.syndicate.core.amqp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.microsoft.bot.schema.Activity;
import io.awspring.cloud.sqs.annotation.SqsListener;
import io.maestro3.sdk.internal.util.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.annotation.SyndiEnabled;
import team.syndicate.core.model.TeamsEvent;
import team.syndicate.core.model.UnknownUserException;
import team.syndicate.core.service.IChatController;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.core.utils.NDC2;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


@Service
@SyndiEnabled
public class ProxySqsListener {
    private static final Logger LOG = LoggerFactory.getLogger(ProxySqsListener.class);
    private final IChatController chatController;
    private final Set<String> processingIds = Collections.newSetFromMap(new ConcurrentHashMap<>());

    @Autowired
    public ProxySqsListener(IChatController chatController) {
        this.chatController = chatController;
    }

    @SqsListener(value = "${aws.sqs.bot.queue.name}",
            factory = "syndiSqsListenerFactory")
    public void receiveSyncMessage(String cryptedProxyEventJson) {
        processMessage(cryptedProxyEventJson);
    }

    private void processMessage(String msg) {
        try {
            Map map = JsonUtils.parseJson(msg, Map.class);
            String id = (String) ((Map<?, ?>) map.get("body")).get("id");
            LOG.info("Received chat request {}", id);
            if (processingIds.contains(id)) {
                LOG.warn("Message with id {} already processing", id);
                return;
            }
            String authHeader = (String) map.get("auth");
            TeamsEvent activity = prepareActivity(map, authHeader, id);
            processingIds.add(id);
            try {
                processingIds.add(activity.getId());
                NDC2.push("ACTIVITY:" + activity.getId());
                chatController.processActivity(activity);
            } finally {
                LOG.info("Chat request executed");
                NDC2.pop();
                processingIds.remove(id);
            }
        } catch (UnknownUserException ex) {
            LOG.error("Failed to find user", ex);
        } catch (Exception ex) {
            LOG.error("Failed to process request", ex);
        }
    }

    private TeamsEvent prepareActivity(Map<String, Object> requestParams, String authHeader, String requestId) {
        try {
            Map body = (Map) requestParams.get("body");
            String bodyJson = JsonUtils.convertObjectToJson(body);
            Activity activity = ChatUtils.ACTIVITY_MAPPER.readValue(bodyJson, Activity.class);
            return new TeamsEvent(activity, requestId, authHeader);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}