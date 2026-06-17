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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.service.IChatContextHolder;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */

@Service
public class CleanCommand implements ICommand {
    private final IChatContextHolder holder;

    @Autowired
    public CleanCommand(IChatContextHolder holder) {
        this.holder = holder;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        holder.clean(dto.getRequester().getEmail());
        return TeamsResponse.botMessage("Dialog history was removed for user " + dto.getRequester().getName());
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.CLEAN;
    }
}
