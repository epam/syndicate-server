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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.service.IFtlTeamsTemplateRenderingEngine;
import team.syndicate.entity.db.user.User;
import team.syndicate.management.service.IUserService;
import team.syndicate.reporting.exception.UserNotFoundException;
import team.syndicate.reporting.rendering.IMailTemplateRender;
import team.syndicate.utils.JsonUtils;

import java.util.Map;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 20/08/2025
 */
@Service
public class FtlTeamsTemplateRenderingEngine implements IFtlTeamsTemplateRenderingEngine {
    private static final TypeReference<Object> REF = new TypeReference<>() {};
    private final IMailTemplateRender ftlTemplateRender;
    private final String syndiUser;

    @Autowired
    public FtlTeamsTemplateRenderingEngine(IMailTemplateRender ftlTemplateRender,
                                           @Value("${reporting.inbound.support.syndi.email}") String syndiUser,
                                           IUserService userService) {
        this.ftlTemplateRender = ftlTemplateRender;
        Optional<User> ownerSupportUser = userService.findByEmail(syndiUser);
        if (ownerSupportUser.isEmpty()) {
            throw new UserNotFoundException("Failed to find support email user with email: " + syndiUser);
        }
        this.syndiUser = ownerSupportUser.get().getId();
    }

    @Override
    public String renderTemplate(String template, Map<String, Object> params) {
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            entry.setValue(JsonUtils.parseJson(JsonUtils.convertToJson(entry.getValue()), REF));
        }
        return ftlTemplateRender.doRender(syndiUser, template, params);
    }
}
