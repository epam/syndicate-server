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

package team.syndicate.core.command.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.microsoft.bot.schema.Activity;
import org.apache.commons.text.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.dao.IssueDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.Issue;
import team.syndicate.core.model.IssueStatus;
import team.syndicate.core.service.notifier.ITeamsBotAdapter;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.core.utils.ChatUtils;

import java.util.Map;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class RequestSecretCommand implements ICommand {
    private final ChannelDao channelDao;
    private final IssueDao issueDao;
    private final ITeamsBotAdapter botAdapter;

    @Autowired
    public RequestSecretCommand(ChannelDao channelDao,
                                IssueDao issueDao,
                                ITeamsBotAdapter botAdapter) {
        this.channelDao = channelDao;
        this.issueDao = issueDao;
        this.botAdapter = botAdapter;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.REQUEST_SECRET.getAlias());
        if (split.length > 2) {
            return TeamsResponse.botMessage("Bad request format. Usage: " + CommandEnum.REQUEST_SECRET.getExample());
        }
        Activity activity = dto.getActivity();
        if (!isSupportChannel(activity)) {
            return TeamsResponse.botMessage("Only support channels can manage this issue.");
        }

        String supportThreadId = ChatUtils.extractThreadId(activity);
        Optional<Issue> byThreadId = issueDao.findBySupportThread(supportThreadId);
        if (byThreadId.isEmpty()) {
            return TeamsResponse.botMessage("Failed to find issue in the current thread.");
        }
        Issue issue = byThreadId.get();

        if (issue.getStatus() == IssueStatus.DONE) {
            return TeamsResponse.botMessage("Issue is already closed.");
        }
        String msgToUser = "Support is requesting additional data from you.\n" +
                "Comment: " + split[1];
        Map<String, Object> dataForTemplate = Map.of("response", StringEscapeUtils.escapeJava(msgToUser), "remainder", AiConstants.HELP_PRIVATE);
        Map<String, Object> meta = issue.getMeta();
        try {
            Activity userActivity = ChatUtils.ACTIVITY_MAPPER.readValue((String) meta.get("request"), Activity.class);
            botAdapter.privateMessage(activity.getId(),AiConstants.Templates.Teams.AI_BOT_RESPONSE, dataForTemplate, activity.getServiceUrl(),
                    activity.getConversation().getTenantId(), userActivity.getFrom().getId());
        } catch (JsonProcessingException e) {
            return TeamsResponse.botMessage("Failed to send secret request to user");
        }

        return TeamsResponse.botMessage("Secret data requested");
    }

    private boolean isSupportChannel(Activity activity) {
        String targetChannelId = ChatUtils.extractChannelId(activity);
        Optional<Channel> channel = channelDao.findById(targetChannelId);
        return channel.isPresent();
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.REQUEST_SECRET;
    }
}
