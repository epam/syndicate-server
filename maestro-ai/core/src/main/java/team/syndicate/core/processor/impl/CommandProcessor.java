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

import com.google.common.base.Functions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.ChatType;
import team.syndicate.core.model.EmailResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.model.ProcessorType;
import team.syndicate.core.processor.ICommandProcessor;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 08/07/2024
 */
@Service
public class CommandProcessor implements ICommandProcessor {
    private static final Logger LOG = LoggerFactory.getLogger(CommandProcessor.class);
    private final Map<CommandEnum, ICommand> commands;

    @Autowired
    public CommandProcessor(List<ICommand> commands) {
        this.commands = commands.stream()
                .collect(Collectors.toMap(ICommand::getType, Functions.identity()));
    }

    @Override
    public ChatResponse process(ChatRequest request) {
        LOG.info("Processing command request {}", request.getCommand());
        if (request.getChatType() == ChatType.EMAIL){
            return EmailResponse.botMessage("Commands available only from teams chat", Collections.emptyMap());
        }
        ChatResponse response;
        try {
            CommandEnum relatedCommand = request.getCommand();
            if (relatedCommand != null && commands.containsKey(relatedCommand) && !relatedCommand.isDisabled()) {
                response = commands.get(relatedCommand).process(request);
                LOG.info("Command {} executed", request.getCommand());
            } else {
                response = TeamsResponse.botMessage("Command not found", Collections.emptyMap());
                LOG.info("Command not recognized");
            }
        } catch (Exception ex) {
            LOG.error("Failed to process command", ex);
            response = TeamsResponse.botMessage("Bad request", Collections.emptyMap());
        }
        return response;
    }

    @Override
    public ProcessorType getType() {
        return ProcessorType.COMMAND;
    }
}
