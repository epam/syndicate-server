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

package team.syndicate.management.script.impl;

import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.script.SdkScript;
import io.maestro3.sdk.v3.request.script.DescribeScriptRequest;
import io.maestro3.sdk.v3.request.script.RemoveScriptsRequest;
import io.maestro3.sdk.v3.request.script.UploadScriptRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import team.syndicate.entity.db.agent.PrivateAgentInfo;
import team.syndicate.entity.db.file.FileInfo;
import team.syndicate.entity.db.file.FileInfoStorageData;
import team.syndicate.entity.db.file.FileInfoStorageType;
import team.syndicate.entity.db.file.FileInfoType;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.script.UserScriptDto;
import team.syndicate.entity.script.params.DeleteScriptsParams;
import team.syndicate.entity.script.params.DescribeScriptParams;
import team.syndicate.entity.script.params.ListScriptsParams;
import team.syndicate.entity.script.params.UploadScriptParams;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.script.IUserScriptManagementService;
import team.syndicate.management.service.IFileInfoService;
import team.syndicate.management.service.IPrivateAgentService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class UserScriptManagementService implements IUserScriptManagementService {

    private static final Logger LOG = LoggerFactory.getLogger(UserScriptManagementService.class);

    private static final Set<String> ALLOWED_SCRIPT_EXTENSIONS = Set.of("sh", "bat", "cmd", "ps1");
    private static final Pattern SCRIPT_NAME_PATTERN = Pattern.compile("^[-a-z0-9._]{6,32}$");
    private static final int MAX_SCRIPT_SIZE_KB = 8;
    private static final String INVALID_SCRIPT_NAME_ERROR_MESSAGE = "Script name bust be 6-32 characters long and contain lower case letters, numbers or .-_ symbols";
    private static final String INVALID_SCRIPT_EXTENSION_ERROR_MESSAGE = "Allowed script extensions are: " + String.join(",", ALLOWED_SCRIPT_EXTENSIONS);
    private static final String SCRIPT_ALREADY_EXISTS_ERROR_MESSAGE = "Script already exists";
    private static final String INVALID_SCRIPT_SIZE_ERROR_MESSAGE = "Script size must not be greater than " + MAX_SCRIPT_SIZE_KB + "kB";

    private final ITenantService tenantService;
    private final IFileInfoService fileInfoService;
    private final IPrivateAgentService agentService;
    private final IAgentClientFactory agentClientFactory;

    @Autowired
    public UserScriptManagementService(ITenantService tenantService,
                                       IFileInfoService fileInfoService,
                                       IPrivateAgentService agentService,
                                       IAgentClientFactory agentClientFactory) {
        this.tenantService = tenantService;
        this.fileInfoService = fileInfoService;
        this.agentService = agentService;
        this.agentClientFactory = agentClientFactory;
    }

    @Override
    public FileInfo uploadUserScript(final UploadScriptParams params) {
        final String cloud = params.getCloud();
        final String tenantDisplayName = params.getTenantDisplayName();
        final String scriptName = params.getScriptName();
        final String content = params.getContent();
        final String owner = params.getOwner();

        final Tenant tenant = tenantService.findByDisplayNameOrThrowException(tenantDisplayName, cloud);
        validateScriptName(scriptName);
        final boolean scriptAlreadyExists = fileInfoService.isFileExist(tenant.getName(), scriptName, FileInfoType.USER_SCRIPT, owner);
        if (scriptAlreadyExists) {
            throw new BadRequestException(SCRIPT_ALREADY_EXISTS_ERROR_MESSAGE);
        }
        final int contentSize = content.getBytes().length;
        if (DataSize.ofKilobytes(MAX_SCRIPT_SIZE_KB).toBytes() < contentSize) {
            throw new BadRequestException(INVALID_SCRIPT_SIZE_ERROR_MESSAGE);
        }

        final Map<String, String> agentSpreading = uploadScriptToAgents(tenant, scriptName, content, owner);
        final FileInfoStorageData storageData = new FileInfoStorageData()
                .withStorageType(FileInfoStorageType.PRIVATE_AGENT)
                .withStorageParams(Collections.singletonMap(FileInfoStorageData.Fields.PRIVATE_AGENT_SPREADING, agentSpreading));
        final FileInfo fileInfo = new FileInfo()
                .withName(scriptName)
                .withCloud(tenant.getCloud())
                .withTenantName(tenant.getName())
                .withTenantDisplayName(tenant.getDisplayName())
                .withType(FileInfoType.USER_SCRIPT)
                .withSize(contentSize)
                .withOwner(owner)
                .withStorageData(storageData);
        fileInfoService.save(fileInfo);
        return fileInfo;
    }

    private void validateScriptName(final String scriptName) {
        final int lastDotIndex = scriptName.lastIndexOf(".");
        final String extension = scriptName.substring(lastDotIndex + 1);
        if (!ALLOWED_SCRIPT_EXTENSIONS.contains(extension)) {
            throw new BadRequestException(INVALID_SCRIPT_EXTENSION_ERROR_MESSAGE);
        }
        final String name = scriptName.substring(0, lastDotIndex);
        final Matcher matcher = SCRIPT_NAME_PATTERN.matcher(name);
        if (!matcher.matches()) {
            throw new BadRequestException(INVALID_SCRIPT_NAME_ERROR_MESSAGE);
        }
    }

    private Map<String/*agent id*/, String/*agent file info id*/> uploadScriptToAgents(final Tenant tenant,
                                                                                       final String scriptName,
                                                                                       final String content,
                                                                                       final String owner) {
        final Collection<PrivateAgentInfo> agents = agentService.find(tenant);
        if (CollectionUtils.isEmpty(agents)) {
            return Collections.emptyMap();
        }

        final Map<String, String> result = HashMap.newHashMap(agents.size());
        final UploadScriptRequest uploadScriptRequest = UploadScriptRequest.builder()
                .withCloud(SdkCloud.fromValue(tenant.getCloud()))
                .withTenantName(tenant.getDisplayName())
                .withFileName(buildAgentFileName(owner, scriptName))
                .withContent(content)
                .build();
        for (final PrivateAgentInfo agent : agents) {
            final String agentFileInfoId = uploadUserScriptToAgent(agent, uploadScriptRequest);
            if (StringUtils.isBlank(agentFileInfoId)) {
                LOG.error("Got blank agent file info id for user script {}", scriptName);
                continue;
            }
            result.put(agent.getAgentId(), agentFileInfoId);
        }
        return result;
    }

    private String uploadUserScriptToAgent(final PrivateAgentInfo agent,
                                           final UploadScriptRequest uploadScriptRequest) {
        try {
            final IM3Client agentClient = agentClientFactory.syncClient(agent);
            final M3Result<SdkScript> result = agentClient.scriptManager().uploadScript(StaticPrincipal.getPrincipal(), uploadScriptRequest);
            final Optional<SdkScript> sdkScript = AgentResponseHandler.handleAgentResponseSilently(result);
            return sdkScript.map(SdkScript::getFileInfoId).orElse(null);
        } catch (Exception e) {
            LOG.error("Failed to upload user script {} to agent {}. Reason: {}", uploadScriptRequest.getFileName(),
                    agent.getAgentId(), e.getMessage());
        }
        return null;
    }

    @Override
    public Collection<FileInfo> listUserScripts(final ListScriptsParams params) {
        final String cloud = params.getCloud();
        final String tenantDisplayName = params.getTenantDisplayName();
        final String owner = params.getOwner();

        final Tenant tenant = tenantService.findByDisplayNameOrThrowException(tenantDisplayName, cloud);
        return fileInfoService.list(tenant.getName(), FileInfoType.USER_SCRIPT, owner);
    }

    @Override
    public UserScriptDto describeUserScript(final DescribeScriptParams params) {
        final String cloud = params.getCloud();
        final String tenantDisplayName = params.getTenantDisplayName();
        final String scriptName = params.getScriptName();
        final String owner = params.getOwner();

        final Tenant tenant = tenantService.findByDisplayNameOrThrowException(tenantDisplayName, cloud);
        final FileInfo fileInfo = fileInfoService.find(tenant.getName(), scriptName, FileInfoType.USER_SCRIPT, owner)
                .orElseThrow(() -> new ResourceNotFoundException("User script", scriptName));

        final String scriptContent = getScriptContentFromAgent(tenant, fileInfo);
        return new UserScriptDto(tenant.getDisplayName(), fileInfo.getName(), scriptContent, fileInfo.getOwner(), fileInfo.getFileId());
    }

    private String getScriptContentFromAgent(final Tenant tenant, final FileInfo fileInfo) {
        final Map<String, String> agentSpreading = getAgentSpreading(fileInfo);
        final Optional<String> agentId = agentSpreading.keySet().stream().findAny();
        if (agentId.isEmpty()) {
            return null;
        }
        final Optional<PrivateAgentInfo> agent = agentService.findByAgentId(agentId.get());
        if (agent.isEmpty()) {
            return null;
        }

        final IM3Client agentClient = agentClientFactory.syncClient(agent.get());
        final DescribeScriptRequest request = DescribeScriptRequest.builder()
                .withCloud(SdkCloud.fromValue(tenant.getCloud()))
                .withTenantName(tenant.getDisplayName())
                .withFileName(buildAgentFileName(fileInfo.getOwner(), fileInfo.getName()))
                .build();
        final M3Result<List<SdkScript>> result = agentClient.scriptManager().describeScript(StaticPrincipal.getPrincipal(), request);
        final List<SdkScript> sdkScripts = AgentResponseHandler.handleAgentResponse(result);
        if (CollectionUtils.isEmpty(sdkScripts) || sdkScripts.size() > 1) {
            throw new ServerException("Failed to retrieve script content. Reason: invalid response from private agent");
        }
        return sdkScripts.getFirst().getContent();
    }

    @Override
    public void deleteUserScripts(final DeleteScriptsParams params) {
        final String cloud = params.getCloud();
        final String tenantDisplayName = params.getTenantDisplayName();
        final Set<String> scriptNames = params.getScriptNames();
        final String owner = params.getOwner();

        final Tenant tenant = tenantService.findByDisplayNameOrThrowException(tenantDisplayName, cloud);
        final Collection<FileInfo> fileInfos = fileInfoService.list(
                tenant.getName(), scriptNames, FileInfoType.USER_SCRIPT, owner);
        if (CollectionUtils.isEmpty(fileInfos)) {
            throw new ResourceNotFoundException("User script(s) not found");
        }
        deleteScriptsOnAgents(tenant, fileInfos);

        final Set<String> fileIdsToDelete = fileInfos.stream()
                .map(FileInfo::getFileId)
                .collect(Collectors.toSet());
        fileInfoService.delete(fileIdsToDelete);
    }

    private void deleteScriptsOnAgents(final Tenant tenant, final Collection<FileInfo> scripts) {
        final Map<String, List<String>> filesToDeleteByAgentId = collectFilesToDelete(scripts);
        filesToDeleteByAgentId.forEach((agentId, scriptNames) -> deleteScriptsOnAgent(agentId, scriptNames, tenant));
    }

    private void deleteScriptsOnAgent(final String agentId, final List<String> scriptNames, final Tenant tenant) {
        final Optional<PrivateAgentInfo> agent = agentService.findByAgentId(agentId);
        if (agent.isEmpty()) {
            return;
        }

        try {
            final IM3Client agentClient = agentClientFactory.syncClient(agent.get());
            final RemoveScriptsRequest request = RemoveScriptsRequest.builder()
                    .withCloud(SdkCloud.fromValue(tenant.getCloud()))
                    .withTenantName(tenant.getDisplayName())
                    .withFileNames(scriptNames)
                    .build();
            final M3Result<Void> result = agentClient.scriptManager().removeScripts(StaticPrincipal.getPrincipal(), request);
            AgentResponseHandler.handleAgentResponseSilently(result);
        } catch (Exception e) {
            LOG.error("Failed to delete script from agent {}. Reason: {}", agentId, e.getMessage());
        }
    }

    private Map<String/*agent id*/, List<String/*script name*/>> collectFilesToDelete(final Collection<FileInfo> scripts) {
        final Map<String, List<String>> result = new HashMap<>();
        for (final FileInfo script : scripts) {
            final Map<String, String> agentSpreading = getAgentSpreading(script);
            if (CollectionUtils.isEmpty(agentSpreading)) {
                continue;
            }

            agentSpreading.forEach((agentId, agentFileInfoId) -> {
                List<String> scriptNames = result.computeIfAbsent(agentId, key -> new ArrayList<>());
                scriptNames.add(buildAgentFileName(script.getOwner(), script.getName()));
            });
        }
        return result;
    }

    private Map<String, String> getAgentSpreading(final FileInfo fileInfo) {
        final FileInfoStorageData storageData = fileInfo.getStorageData();
        if (FileInfoStorageType.PRIVATE_AGENT != storageData.getStorageType()) {
            throw new IllegalStateException(String.format("User script %s has invalid storage type", fileInfo.getName()));
        }
        Object agentSpreadingObject = storageData.getStorageParams().get(FileInfoStorageData.Fields.PRIVATE_AGENT_SPREADING);
        if (agentSpreadingObject == null) {
            return Collections.emptyMap();
        }
        return (Map<String, String>) agentSpreadingObject;
    }

    private String buildAgentFileName(final String owner, final String fileName) {
        return String.format("%s:%s", owner, fileName);
    }
}
