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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.entity.db.reporting.UserMailTemplate;
import team.syndicate.entity.db.user.User;
import team.syndicate.entity.reporting.params.CreateUserMailTemplateParams;
import team.syndicate.entity.reporting.params.DeleteUserMailTemplateParams;
import team.syndicate.entity.reporting.params.ListUserMailTemplatesParams;
import team.syndicate.entity.reporting.params.UpdateUserMailTemplateParams;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.reporting.IReportingManager;
import team.syndicate.management.service.ISettingService;
import team.syndicate.management.service.IUserService;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;


@Service
public class RestoreDefaultTemplatesCommand implements ICommand {

    private static final Logger LOG = LoggerFactory.getLogger(RestoreDefaultTemplatesCommand.class);

    private final ISettingService settingService;
    private final ChannelDao channelDao;
    private final IReportingManager reportingManager;
    private final IUserService userService;
    private final ReentrantLock executionLock = new ReentrantLock();
    private final String ownerEmail;
    private final String templatesDir1;
    private final String templatesDir2;

    @Autowired
    public RestoreDefaultTemplatesCommand(ISettingService settingService,
                                          ChannelDao channelDao,
                                          IReportingManager reportingManager,
                                          IUserService userService,
                                          @Value("${reporting.inbound.support.syndi.email}") String ownerEmail,
                                          @Value("${reporting.templates.email.templates:templates}") String templatesDir1,
                                          @Value("${reporting.templates.teams.templates:teams_v2/users}") String templatesDir2) {
        this.settingService = settingService;
        this.channelDao = channelDao;
        this.reportingManager = reportingManager;
        this.userService = userService;
        this.ownerEmail = ownerEmail;
        this.templatesDir1 = templatesDir1;
        this.templatesDir2 = templatesDir2;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        Optional<List<String>> supportUsersOpt = settingService.getValue(SettingConstants.TEAMS_SUPPORT_USERS);
        if (supportUsersOpt.isEmpty()) {
            return TeamsResponse.botMessage("Incorrect support user configuration");
        }
        if (!supportUsersOpt.get().contains(dto.getRequester().getName())) {
            return TeamsResponse.botMessage("User doesn't have permission to manage support channels");
        }

        // Must be executed from support channel
        String targetChannelId = ChatUtils.extractChannelId(dto.getActivity());
        Optional<Channel> channelOpt = channelDao.findById(targetChannelId);
        if (channelOpt.isEmpty()) {
            return TeamsResponse.botMessage("Command can be executed only from support channel");
        }

        if (!executionLock.tryLock()) {
            return TeamsResponse.botMessage("Templates restore in progress");
        }

        try {
            if (ownerEmail == null || ownerEmail.isBlank()) {
                return TeamsResponse.botMessage("Missing property: reporting.inbound.support.syndi.email");
            }
            Optional<User> ownerOpt = userService.findByEmail(ownerEmail);
            if (ownerOpt.isEmpty()) {
                return TeamsResponse.botMessage("Failed to find support email user with email: " + ownerEmail);
            }
            String ownerId = ownerOpt.get().getId();

            // Load template content from resources
            Map<String, String> templateContents = new HashMap<>();
            templateContents.putAll(loadTemplateFiles(templatesDir1, true));
            templateContents.putAll(loadTemplateFiles(templatesDir2, true));

            // Load existing templates for owner
            List<UserMailTemplate> existingTemplates = reportingManager
                    .listUserTemplates(new ListUserMailTemplatesParams().withOwner(ownerId))
                    .stream().toList();

            Set<String> existingIds = existingTemplates.stream()
                    .map(UserMailTemplate::getNotificationId)
                    .collect(Collectors.toSet());

            // Stats
            List<String> created = new ArrayList<>();
            List<String> updated = new ArrayList<>();
            List<String> deleted = new ArrayList<>();
            Map<String, String> failed = new LinkedHashMap<>();

            // Create or update
            for (Map.Entry<String, String> entry : templateContents.entrySet()) {
                String notificationId = entry.getKey();
                String content = entry.getValue();
                try {
                    if (existingIds.contains(notificationId)) {
                        UpdateUserMailTemplateParams upd = new UpdateUserMailTemplateParams()
                                .withOwner(ownerId)
                                .withNotificationId(notificationId)
                                .withTemplateContent(content);
                        reportingManager.updateUserTemplate(upd);
                        updated.add(notificationId);
                    } else {
                        CreateUserMailTemplateParams create = new CreateUserMailTemplateParams()
                                .withOwner(ownerId)
                                .withNotificationId(notificationId)
                                .withTemplateContent(content)
                                .withDescription(notificationId.replace('_', ' ') + " ftl template");
                        reportingManager.createUserTemplate(create);
                        created.add(notificationId);
                    }
                } catch (Exception ex) {
                    LOG.error("Failed to upsert template: {}", notificationId, ex);
                    failed.put(notificationId, ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage());
                }
            }

            // Delete templates missing in files
            Set<String> fileIds = templateContents.keySet();
            for (UserMailTemplate t : existingTemplates) {
                if (!fileIds.contains(t.getNotificationId())) {
                    try {
                        DeleteUserMailTemplateParams del = new DeleteUserMailTemplateParams()
                                .withOwner(ownerId)
                                .withNotificationId(t.getNotificationId());
                        reportingManager.deleteUserTemplate(del);
                        deleted.add(t.getNotificationId());
                    } catch (Exception ex) {
                        LOG.error("Failed to delete template: {}", t.getNotificationId(), ex);
                        failed.put(t.getNotificationId(), ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage());
                    }
                }
            }

            String report = buildReport(created, updated, deleted, failed);
            return TeamsResponse.botMessage("Templates restore finished.\n" + report);

        } catch (Exception e) {
            LOG.error("Failed to restore default templates", e);
            return TeamsResponse.botMessage("Failed to restore default templates");
        } finally {
            executionLock.unlock();
        }
    }

    public Map<String, String> loadTemplateFiles(String dirPath, boolean recursive) {
        Map<String, String> templates = new LinkedHashMap<>();
        try {
            String base = dirPath.endsWith("/") ? dirPath : dirPath + "/";
            String mask = recursive ? "**/*.ftl" : "*.ftl";
            String pattern = "classpath*:" + base + mask;

            var resolver = new PathMatchingResourcePatternResolver(
                    Thread.currentThread().getContextClassLoader());

            Resource[] resources = resolver.getResources(pattern);

            for (Resource r : resources) {
                if (!r.exists() || !r.isReadable()) continue;
                String filename = Objects.requireNonNull(r.getFilename());
                String key = filename.substring(0, filename.length() - ".ftl".length());
                try (var is = r.getInputStream()) {
                    String content = StreamUtils.copyToString(is, StandardCharsets.UTF_8);
                    templates.put(key, content);
                }
            }
        } catch (Exception e) {
            LOG.error("Failed to load template files from resources: {}", dirPath, e);
            return Collections.emptyMap();
        }
        return templates;
    }

    private String buildReport(List<String> created,
                               List<String> updated,
                               List<String> deleted,
                               Map<String, String> failed) {
        StringBuilder sb = new StringBuilder();
        if (!created.isEmpty()) {
            sb.append(buildListSection("Created templates", created)).append("\n");
        }
        if (!updated.isEmpty()) {
            sb.append(buildListSection("Updated templates", updated)).append("\n");
        }
        if (!deleted.isEmpty()) {
            sb.append(buildListSection("Deleted templates", deleted)).append("\n");
        }
        if (!failed.isEmpty()) {
            sb.append(buildFailedTable("Failed operations", failed)).append("\n");
        }
        if (created.isEmpty() && updated.isEmpty() && deleted.isEmpty() && failed.isEmpty()) {
            sb.append("No data to display.");
        }
        return sb.toString().trim();
    }

    private String buildListSection(String title, List<String> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("### ").append(title).append("\n\n");
        sb.append("| Notification ID |\n");
        sb.append("|-----------------|\n");
        for (String id : items) {
            sb.append("| ").append(id).append(" |\n");
        }
        return sb.toString();
    }

    private String buildFailedTable(String title, Map<String, String> failures) {
        StringBuilder sb = new StringBuilder();
        sb.append("### ").append(title).append("\n\n");
        sb.append("| Notification ID | Error |\n");
        sb.append("|-----------------|-------|\n");
        for (Map.Entry<String, String> e : failures.entrySet()) {
            sb.append("| ").append(e.getKey()).append(" | ").append(e.getValue()).append(" |\n");
        }
        return sb.toString();
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.RESTORE_DEFAULT_TEMPLATES;
    }
}
