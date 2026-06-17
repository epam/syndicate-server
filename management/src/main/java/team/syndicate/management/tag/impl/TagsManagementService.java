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

package team.syndicate.management.tag.impl;

import io.maestro3.sdk.v3.client.IM3Client;
import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.StaticPrincipal;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.instance.SdkResourceTagDto;
import io.maestro3.sdk.v3.request.tag.DeleteTagsRequest;
import io.maestro3.sdk.v3.request.tag.UpdateTagsRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.instance.Instance;
import team.syndicate.entity.tag.TagActionResult;
import team.syndicate.entity.tag.params.DeleteInstanceTagsParams;
import team.syndicate.entity.tag.params.DescribeInstanceTagsParams;
import team.syndicate.entity.tag.params.IInstanceTagsParams;
import team.syndicate.entity.tag.params.UpdateInstanceTagsParams;
import team.syndicate.management.agent.client.IAgentClientFactory;
import team.syndicate.management.agent.response.AgentResponseHandler;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.service.IInstanceService;
import team.syndicate.management.tag.ITagsManagementService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TagsManagementService implements ITagsManagementService {

    private static final String TAG_KEY_NOT_ATTACHED_ERROR = "Tag key %s is not attached to instance";
    private static final String TAG_KEY_ALREADY_ATTACHED_ERROR = "Tag key %s already attached to instance";
    private static final Pattern TAG_KEY_PATTERN = Pattern.compile("[a-zA-Z0-9=\\-_.,:/\\s]{1,128}");
    private static final Pattern TAG_VALUE_PATTERN = Pattern.compile("[a-zA-Z0-9=\\-_@.,:/\\s]{1,128}");
    public static final String TAG_KEY_ERROR_MESSAGE = "The tag key must be up to 128 symbols and can include Latin alphanumeric characters ('a-z', 'A-Z', '0-9'), and symbols (=\\-_.,:/).";
    public static final String TAG_VALUE_ERROR_MESSAGE = "The tag value must be up to 128 symbols and can include Latin alphanumeric characters ('a-z', 'A-Z', '0-9'), and symbols (=\\-_.,:/@).";

    private final IInstanceService instanceService;
    private final IAgentClientFactory clientFactory;

    @Autowired
    public TagsManagementService(IInstanceService instanceService,
                                 IAgentClientFactory clientFactory) {
        this.instanceService = instanceService;
        this.clientFactory = clientFactory;
    }

    @Override
    public Map<String, String> describeInstanceTags(final DescribeInstanceTagsParams params) {
        final Instance instance = getInstance(params);
        return instance.getTags();
    }

    @Override
    public Collection<TagActionResult> deleteInstanceTags(final DeleteInstanceTagsParams params) {
        final Instance instance = getInstance(params);
        final Map<String, String> instanceTags = instance.getTags();
        if (CollectionUtils.isEmpty(instanceTags)) {
            throw new ServerException(String.format("Instance %s has no tags attached", instance.getInstanceId()));
        }

        final Map<String, String> currentTags = new HashMap<>(instanceTags);
        final Set<String> tagKeysToDelete = params.tagKeysToDelete();
        final Collection<TagActionResult> results = new ArrayList<>(tagKeysToDelete.size());
        final Set<String> actualTagKeysToDelete = new HashSet<>();
        for (final String tagKeyToDelete : tagKeysToDelete) {
            final String tagValue = currentTags.remove(tagKeyToDelete);
            final TagActionResult actionResult = Optional.ofNullable(tagValue)
                    .map(value -> TagActionResult.success(tagKeyToDelete, tagValue))
                    .orElse(TagActionResult.failure(tagKeyToDelete, null, String.format(TAG_KEY_NOT_ATTACHED_ERROR, tagKeyToDelete)));
            results.add(actionResult);
            if (actionResult.isSuccess()) {
                actualTagKeysToDelete.add(tagKeyToDelete);
            }
        }

        if (CollectionUtils.isEmpty(actualTagKeysToDelete)) {
            return results;
        }

        deleteInstanceTags(instance, actualTagKeysToDelete, "Failed to delete tags for instance " + instance.getInstanceId());
        instanceService.deleteTags(instance, tagKeysToDelete);
        return results;
    }

    @Override
    public Collection<TagActionResult> updateInstanceTags(final UpdateInstanceTagsParams params) {
        final Instance instance = getInstance(params);
        final Map<String, String> userTags = new HashMap<>(params.newTags());
        final Collection<TagActionResult> results = new ArrayList<>(userTags.size());
        final Map<String, String> tagsToAdd = new HashMap<>();
        userTags.forEach((userTagKey, userTagValue) -> {
            final TagActionResult actionResult = validateUserTag(userTagKey, userTagValue, instance.getTags(), params.overwrite());
            if (actionResult.isSuccess()) {
                tagsToAdd.put(userTagKey, userTagValue);
            }
            results.add(actionResult);
        });

        updateInstanceTags(instance, tagsToAdd, params.overwrite());
        return results;
    }

    private TagActionResult validateUserTag(final String userTagKey, final String userTagValue,
                                            final Map<String, String> instanceTags,
                                            final boolean overwrite) {
        final boolean userTagKeyValid = isValid(userTagKey, TAG_KEY_PATTERN);
        if (!userTagKeyValid) {
            return TagActionResult.failure(userTagKey, userTagValue, TAG_KEY_ERROR_MESSAGE);
        }
        final boolean userTagValueValid = isValid(userTagValue, TAG_VALUE_PATTERN);
        if (!userTagValueValid) {
            return TagActionResult.failure(userTagKey, userTagValue, TAG_VALUE_ERROR_MESSAGE);
        }
        if (overwrite || CollectionUtils.isEmpty(instanceTags)) {
            return TagActionResult.success(userTagKey, userTagValue);
        }
        if (instanceTags.containsKey(userTagKey)) {
            return TagActionResult.failure(userTagKey, userTagValue, String.format(TAG_KEY_ALREADY_ATTACHED_ERROR, userTagKey));
        }
        return TagActionResult.success(userTagKey, userTagValue);
    }

    private boolean isValid(final String tagPart, final Pattern pattern) {
        if (StringUtils.isBlank(tagPart)) {
            return false;
        }

        final Matcher matcher = pattern.matcher(tagPart);
        return matcher.matches();
    }

    private void updateInstanceTags(final Instance instance,
                                    final Map<String, String> tagsToAdd,
                                    final boolean overwrite) {
        Map<String, String> instanceTags = new HashMap<>(instance.getTags());
        if (overwrite && CollectionUtils.isNotEmpty(instanceTags)) {
            deleteInstanceTags(instance, instanceTags.keySet(),
                    "Failed to delete previous tags for instance " + instance.getInstanceId());
            instanceTags.clear();
        }
        final IM3Client agentClient = clientFactory.syncRegionClient(instance.getRegionName());
        final UpdateTagsRequest updateTagsRequest = UpdateTagsRequest.builder()
                .withCloud(SdkCloud.fromValue(instance.getCloud()))
                .withTenantName(instance.getTenantDisplayName())
                .withRegion(instance.getRegionName())
                .withInstanceId(instance.getInstanceId())
                .withTags(tagsToAdd)
                .build();
        final M3Result<List<SdkResourceTagDto>> agentResult = agentClient.resourceManager()
                .updateTags(StaticPrincipal.getPrincipal(), updateTagsRequest);
        AgentResponseHandler.handleAgentResponse(agentResult, "Failed to update tags for instance " + instance.getInstanceId());
        instanceTags.putAll(tagsToAdd);
        instanceService.updateTags(instance, instanceTags);
    }

    private void deleteInstanceTags(final Instance instance, final Set<String> tagKeysToDelete,
                                    final String errorMessage) {
        final IM3Client agentClient = clientFactory.syncRegionClient(instance.getRegionName());
        final DeleteTagsRequest deleteTagsRequest = DeleteTagsRequest.builder()
                .withCloud(SdkCloud.fromValue(instance.getCloud()))
                .withTenantName(instance.getTenantDisplayName())
                .withRegion(instance.getRegionName())
                .withInstanceId(instance.getInstanceId())
                .withTags(tagKeysToDelete)
                .build();
        final M3Result<List<SdkResourceTagDto>> agentResult = agentClient.resourceManager()
                .deleteTags(StaticPrincipal.getPrincipal(), deleteTagsRequest);
        AgentResponseHandler.handleAgentResponse(agentResult, errorMessage);
    }

    private Instance getInstance(final IInstanceTagsParams params) {
        final String cloud = params.getCloud();
        final String tenantDisplayName = params.getTenantDisplayName();
        final String regionName = params.getRegionName();
        final String instanceId = params.getInstanceId();
        return instanceService.find(cloud, tenantDisplayName, regionName, instanceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Instance %s not found for tenant %s in region %s", instanceId, tenantDisplayName, regionName)));
    }
}
