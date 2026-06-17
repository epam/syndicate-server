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

package team.syndicate.management.conversion;

import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.model.ScheduleType;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceTag;
import io.maestro3.schedule.engine.model.task.FixedTimeTaskDescriptor;
import io.maestro3.schedule.engine.model.task.IScheduledTaskDescriptor;
import io.maestro3.schedule.engine.model.task.PeriodicalScheduledTaskDescriptor;
import io.maestro3.schedule.engine.model.task.RegularScheduledTaskDescriptor;
import io.maestro3.sdk.v3.model.SdkCloud;
import io.maestro3.sdk.v3.model.instance.SdkInstance;
import io.maestro3.sdk.v3.model.instance.SdkKeyPair;
import io.maestro3.sdk.v3.model.instance.SdkResourceTag;
import io.maestro3.sdk.v3.model.instance.SdkResourceTagDto;
import io.maestro3.sdk.v3.model.locks.SdkLock;
import io.maestro3.sdk.v3.model.resource.SdkRegionInfo;
import io.maestro3.sdk.v3.model.resource.SdkTenantInfo;
import io.maestro3.sdk.v3.model.schedule.SdkSchedule;
import io.maestro3.sdk.v3.model.script.SdkScript;
import io.maestro3.sdk.v3.model.terraform.TerraformTaskVariable;
import io.maestro3.sdk.v3.model.terraform.template.SdkInfrastructureStack;
import io.maestro3.sdk.v3.model.terraform.template.SdkInfrastructureTemplate;
import io.maestro3.sdk.v3.model.terraform.template.SdkTemplateStatus;
import io.maestro3.sdk.v3.model.terraform.template.SdkTemplateType;
import io.maestro3.sdk.v3.model.terraform.template.SdkTerraformTemplateFormat;
import io.maestro3.sdk.v3.model.terraform.template.SdkTerraformTemplateVariable;
import io.maestro3.sdk.v3.model.terraform.template.VariableType;
import team.syndicate.entity.db.file.FileInfo;
import team.syndicate.entity.db.schedule.ScheduleResourceDescriptor;
import team.syndicate.entity.db.schedule.ScheduleResourceSelectionType;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.entity.db.schedule.ScheduleTaskDescriptor;
import team.syndicate.entity.db.ssh_key.SshKey;
import team.syndicate.entity.db.ssh_key.SshKeySpread;
import team.syndicate.entity.db.ssh_key.SshKeySpreadStatus;
import team.syndicate.entity.db.terraform.TerraformStack;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.script.UserScriptDto;
import team.syndicate.entity.ssh_key.SshKeyDto;
import team.syndicate.entity.tag.TagActionResult;
import team.syndicate.terraform.engine.management.model.TerraformTemplateLockInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateFormat;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformVariableType;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Converter {

    private Converter() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static class Script {

        private Script() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static SdkScript convert(final FileInfo fileInfo) {
            return new SdkScript(fileInfo.getTenantDisplayName(), fileInfo.getName(), null,
                    fileInfo.getOwner(), fileInfo.getFileId());
        }

        public static SdkScript convert(final UserScriptDto userScriptDto) {
            return new SdkScript(userScriptDto.tenantDisplayName(), userScriptDto.fileName(), userScriptDto.content(),
                    userScriptDto.owner(), userScriptDto.fileInfoId());
        }
    }

    public static class SshKeyPair {
        private SshKeyPair() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static SshKey convert(final SshKeyDto sshKeyDto, final List<SshKeySpread> spreads) {
            return new SshKey()
                    .withOwner(sshKeyDto.getOwner())
                    .withName(sshKeyDto.getName())
                    .withPublicPart(sshKeyDto.getPublicPart())
                    .withSpreads(spreads);
        }

        public static SdkKeyPair convert(final SshKeyDto sshKeyDto) {
            return new SdkKeyPair()
                    .setCloud(Optional.ofNullable(sshKeyDto.getCloud()).map(SdkCloud::fromValue).orElse(null))
                    .setTenant(sshKeyDto.getTenant())
                    .setRegion(sshKeyDto.getRegion())
                    .setName(sshKeyDto.getName())
                    .setStatus(sshKeyDto.getStatus())
                    .setPublicPart(sshKeyDto.getPublicPart())
                    .setPrivatePart(sshKeyDto.getPrivateKey())
                    .setEmail(sshKeyDto.getOwner())
                    .setMaestroStatus(sshKeyDto.getStatus());
        }

        public static Collection<SshKeyDto> convert(final SshKey sshKey) {
            return sshKey.getSpreads().stream()
                    .map(spread -> new SshKeyDto()
                            .withCloud(spread.getCloud())
                            .withTenant(spread.getTenantDisplayName())
                            .withRegion(spread.getRegionName())
                            .withName(sshKey.getName())
                            .withStatus(convert(spread.getStatus(), spread.getStatusMessage()))
                            .withOwner(sshKey.getOwner()))
                    .toList();
        }

        public static String convert(final SshKeySpreadStatus status, final String statusMessage) {
            if (SshKeySpreadStatus.FAILED == status && StringUtils.isNotBlank(statusMessage)) {
                return String.format("%s - %s", status, statusMessage);
            }
            return Optional.ofNullable(status).map(Enum::name).orElse(null);
        }
    }

    public static class Lock {
        private Lock() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static SdkLock convert(final TerraformTemplateLockInfo lockInfo) {
            return Optional.ofNullable(lockInfo)
                    .map(lock -> new SdkLock(null, null, lock.getDescription(), lock.isSealed(),
                            lock.getExpiration(), lock.getRequester()))
                    .orElse(new SdkLock());
        }
    }

    public static class Terraform {
        private Terraform() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static SdkTerraformTemplateFormat convertToSdk(final TemplateFormat format) {
            return SdkTerraformTemplateFormat.valueOf(format.name());
        }

        public static SdkInfrastructureTemplate convertToSdk(final TerraformTemplate terraformTemplate) {
            final SdkInfrastructureTemplate result = new SdkInfrastructureTemplate();
            result.setTenantName(terraformTemplate.getTenantDisplayName());
            result.setTemplateName(terraformTemplate.getName());
            result.setCloud(SdkCloud.fromValue(terraformTemplate.getCloud()));
            result.setTemplateType(SdkTemplateType.TERRAFORM);
            result.setStatus(SdkTemplateStatus.fromValue(terraformTemplate.getStatus().name()));
            result.setDescription(terraformTemplate.getDescription());
            result.setOwner(terraformTemplate.getOwner());
            result.setCreationTimestamp(terraformTemplate.getCreationTimestamp());
            result.setStackCreationTimestamp(terraformTemplate.getStackCreationTimestamp());
            result.setStackModificationTimestamp(terraformTemplate.getStackLastModificationTimestamp());
            result.setStackId(terraformTemplate.getStackId());
            result.setLastModificationTimestamp(terraformTemplate.getLastModificationTimestamp());
            result.setTemplateFormat(convertToSdk(terraformTemplate.getFormat()));
            result.setTemplateUuid(terraformTemplate.getTemplateId());
            result.setMultistack(terraformTemplate.isMultiStack());
            result.setTemplateVariables(convertToSdkTemplateVariables(terraformTemplate.getTemplateVariables()));
            result.setPredefinedVariables(convertToSdkUserVariables(terraformTemplate.getVariables(), terraformTemplate.getTemplateVariables()));
            return result;
        }

        public static Map<String, SdkTerraformTemplateVariable> convertToSdkTemplateVariables(final Map<String, TerraformTemplateVariable> templateVariableMap) {
            if (CollectionUtils.isEmpty(templateVariableMap)) {
                return Collections.emptyMap();
            }

            return templateVariableMap.values().stream()
                    .map(Converter.Terraform::convertToSdk)
                    .collect(Collectors.toMap(SdkTerraformTemplateVariable::getName, Function.identity()));
        }

        public static SdkTerraformTemplateVariable convertToSdk(final TerraformTemplateVariable templateVariable) {
            if (templateVariable == null) {
                return null;
            }

            final SdkTerraformTemplateVariable sdkVariable = new SdkTerraformTemplateVariable();
            sdkVariable.setName(templateVariable.getName());
            sdkVariable.setType(convertToSdk(templateVariable.getType()));
            sdkVariable.setDefaultValue(templateVariable.getDefaultValue());
            sdkVariable.setDescription(templateVariable.getDescription());
            sdkVariable.setSensitive(templateVariable.isSensitive());
            return sdkVariable;
        }

        public static Map<String, SdkTerraformTemplateVariable> convertToSdkUserVariables(final Map<String, TerraformUserVariable> userVariableMap,
                                                                                          final Map<String, TerraformTemplateVariable> templateVariableMap) {
            if (CollectionUtils.isEmpty(userVariableMap)) {
                return Collections.emptyMap();
            }

            return userVariableMap.values().stream()
                    .map(userVariable -> Converter.Terraform.convertToSdk(userVariable, templateVariableMap.get(userVariable.getName())))
                    .collect(Collectors.toMap(SdkTerraformTemplateVariable::getName, Function.identity()));
        }

        public static SdkTerraformTemplateVariable convertToSdk(final TerraformUserVariable userVariable,
                                                                final TerraformTemplateVariable templateVariable) {
            if (userVariable == null) {
                return null;
            }

            final SdkTerraformTemplateVariable sdkVariable = new SdkTerraformTemplateVariable();
            sdkVariable.setName(userVariable.getName());
            sdkVariable.setType(convertToSdk(userVariable.getType()));
            sdkVariable.setValue(userVariable.getValue());
            sdkVariable.setDescription(templateVariable.getDescription());
            sdkVariable.setSensitive(templateVariable.isSensitive());
            return sdkVariable;
        }

        public static VariableType convertToSdk(final TerraformVariableType terraformVariableType) {
            return switch (terraformVariableType) {
                case BOOL -> VariableType.BOOL;
                case NUMBER, STRING -> VariableType.STRING;
                case LIST, SET, TUPLE -> VariableType.LIST;
                case MAP -> VariableType.MAP;
                default -> VariableType.COMPLEX;
            };
        }

        public static SdkInfrastructureStack convertToSdk(final TerraformStack stack) {
            final SdkInfrastructureStack result = new SdkInfrastructureStack();
            result.setTenantName(stack.getTenantName());
            result.setTemplateName(stack.getTemplateName());
            result.setCloud(SdkCloud.fromValue(stack.getCloud()));
            result.setTemplateType(SdkTemplateType.TERRAFORM);
            result.setStatus(SdkTemplateStatus.fromValue(stack.getStatus().name()));
            result.setDescription(stack.getDescription());
            result.setOwner(stack.getOwner());
            result.setStackCreationTimestamp(stack.getCreationTimestamp());
            result.setStackModificationTimestamp(stack.getLastModificationTimestamp());
            result.setStackId(stack.getStackId());
            result.setTemplateFormat(SdkTerraformTemplateFormat.HCL);
            result.setTemplateUuid(stack.getTemplateId());
            result.setPassStack(StringUtils.isNotBlank(stack.getServiceEntryId()));
            result.setTemplateRemoved(false);
            return result;
        }

        public static Map<String, TerraformUserVariable> convertRequestVariables(final Map<String, TerraformTaskVariable> requestVariables) {
            if (CollectionUtils.isEmpty(requestVariables)) {
                return Collections.emptyMap();
            }

            return requestVariables.values().stream()
                    .map(Converter.Terraform::convertRequestVariable)
                    .collect(Collectors.toMap(TerraformUserVariable::getName, Function.identity()));
        }

        private static TerraformUserVariable convertRequestVariable(final TerraformTaskVariable requestVariable) {
            final TerraformVariableType type = TerraformVariableType.valueOf(requestVariable.getType().name());
            return new TerraformUserVariable()
                    .withName(requestVariable.getName())
                    .withType(type)
                    .withValue(requestVariable.getValue());
        }
    }

    public static class Instance {
        private Instance() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static team.syndicate.entity.db.instance.Instance convert(final SdkInstance sdkInstance,
                                                                         final team.syndicate.entity.db.region.Region region,
                                                                         final team.syndicate.entity.db.tenant.Tenant tenant,
                                                                         final Map<String, String> tags) {
            return new team.syndicate.entity.db.instance.Instance()
                    .withInstanceId(sdkInstance.getInstanceId())
                    .withInstanceName(sdkInstance.getInstanceName())
                    .withCloud(tenant.getCloud())
                    .withTenantName(tenant.getName())
                    .withTenantDisplayName(tenant.getDisplayName())
                    .withRegionName(region.getName())
                    .withOwner(sdkInstance.getOwner())
                    .withState(sdkInstance.getState().name())
                    .withTags(tags);
        }
    }

    public static class Tag {
        private Tag() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static Map<String, String> convert(final List<SdkResourceTagDto> tagDtos) {
            if (CollectionUtils.isEmpty(tagDtos)) {
                return Collections.emptyMap();
            }
            return tagDtos.stream()
                    .map(SdkResourceTagDto::getTag)
                    .collect(Collectors.toMap(SdkResourceTag::getKey, SdkResourceTag::getValue));
        }

        public static List<SdkResourceTagDto> convert(final Map<String, String> tags) {
            if (CollectionUtils.isEmpty(tags)) {
                return Collections.emptyList();
            }
            return tags.entrySet().stream()
                    .map(entry -> new SdkResourceTag(entry.getKey(), entry.getValue()))
                    .map(SdkResourceTagDto::new)
                    .toList();
        }

        public static TagActionResult convert(final SdkResourceTagDto tagDto) {
            final SdkResourceTag tag = tagDto.getTag();
            final String errorMessage = tagDto.getErrorMessage();
            if (StringUtils.isBlank(errorMessage)) {
                return TagActionResult.success(tag.getKey(), tag.getValue());
            }
            return TagActionResult.failure(tag.getKey(), tag.getValue(), errorMessage);
        }

        public static SdkResourceTagDto convert(final TagActionResult tagActionResult) {
            return new SdkResourceTagDto(new SdkResourceTag(tagActionResult.getTagKey(), tagActionResult.getTagValue()),
                    !tagActionResult.isSuccess() ? tagActionResult.getStatusMessage() : null);
        }
    }

    public static class Tenant {

        private Tenant() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static Collection<SdkTenantInfo> convert(final Collection<team.syndicate.entity.db.tenant.Tenant> tenants) {
            if (CollectionUtils.isEmpty(tenants)) {
                return Collections.emptyList();
            }
            return tenants.stream()
                    .map(Converter.Tenant::convert)
                    .flatMap(Collection::stream)
                    .toList();
        }

        public static Collection<SdkTenantInfo> convert(final team.syndicate.entity.db.tenant.Tenant tenant) {
            return tenant.getRegions().stream()
                    .map(region -> convert(tenant, region))
                    .toList();
        }

        public static SdkTenantInfo convert(final team.syndicate.entity.db.tenant.Tenant tenant,
                                            final team.syndicate.entity.db.region.Region region) {
            final SdkTenantInfo tenantInfo = new SdkTenantInfo();
            tenantInfo.setCloud(SdkCloud.fromValue(tenant.getCloud()));
            tenantInfo.setTenantName(tenant.getDisplayName());
            tenantInfo.setRegion(region.getName());
            tenantInfo.setRegionNativeName(region.getNativeName());
            tenantInfo.setActive(tenantInfo.isActive());
//            tenantInfo.setActivationDate(tenant.getActivationDate());
            tenantInfo.setDeactivationDate(tenant.getDeactivationDate());
            if (tenant.isActive()) {
                tenantInfo.setShapes(region.getShapeMapping().keySet());
            }
            tenantInfo.setTenantState(tenantInfo.getTenantState());
            return tenantInfo;
        }

        public static Collection<SdkTenantInfo> convert(Collection<team.syndicate.entity.db.tenant.Tenant> tenants,
                                                        Map<String, team.syndicate.entity.db.region.Region> regionsMap) {
            if (CollectionUtils.isEmpty(tenants)) {
                return Collections.emptyList();
            }
            return tenants.stream()
                    .map(tenant -> tenant.getRegionNames().stream()
                            .map(regionsMap::get)
                            .filter(Objects::nonNull)
                            .map(region -> convert(tenant, region))
                            .toList())
                    .flatMap(Collection::stream)
                    .toList();
        }
    }

    public static final class Region {

        private Region() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static Collection<SdkRegionInfo> convert(final Collection<team.syndicate.entity.db.region.Region> regions) {
            if (CollectionUtils.isEmpty(regions)) {
                return Collections.emptyList();
            }
            return regions.stream()
                    .map(Region::convert)
                    .toList();
        }

        public static SdkRegionInfo convert(final team.syndicate.entity.db.region.Region region) {
            if (region == null) {
                return null;
            }
            final SdkRegionInfo regionInfo = new SdkRegionInfo();
            regionInfo.setRegion(region.getName());
            regionInfo.setNativeName(region.getNativeName());
            regionInfo.setCloud(SdkCloud.fromValue(region.getCloud()));
            regionInfo.setActive(true);
            return regionInfo;
        }
    }

    public static class Schedule {

        private Schedule() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }

        public static ScheduleType convert(final String typeName) {
            if (StringUtils.isBlank(typeName)) {
                return null;
            }

            return Stream.of(ScheduleType.values())
                    .filter(scheduleType -> scheduleType.name().equalsIgnoreCase(typeName))
                    .findFirst()
                    .orElseGet(() -> switch (typeName) {
                        case "All my instances in region" -> ScheduleType.MY_RESOURCES_IN_REGION;
                        case "All instances in region" -> ScheduleType.RESOURCES_IN_REGION;
                        case "My instances with tag" -> ScheduleType.MY_RESOURCES_WITH_TAG;
                        case "Instances with tag" -> ScheduleType.RESOURCES_WITH_TAG;
                        case "Specified instances" -> ScheduleType.SPECIFIED_RESOURCES;
                        case null, default -> null;
                    });

        }

        public static ScheduleEntity<team.syndicate.entity.db.schedule.Schedule> convert(final team.syndicate.entity.db.schedule.Schedule schedule) {
            final ScheduleResourceDescriptor resourceDescriptor = schedule.getResourceDescriptor();
            return new ScheduleEntity<team.syndicate.entity.db.schedule.Schedule>()
                    .withOriginalSchedule(schedule)
                    .withTenantName(schedule.getTenantName())
                    .withRegionName(schedule.getRegionName())
                    .withScheduleName(schedule.getName())
                    .withDisplayName(schedule.getDisplayName())
                    .withTaskDescriptor(convert(schedule.getTaskDescriptor()))
                    .withScheduleType(schedule.getType())
                    .withOwner(schedule.getOwner())
                    .withNextRun(schedule.getNextRunMillis())
                    .withNextAction(schedule.getNextAction())
                    .withLastRun(schedule.getLastRunMillis())
                    .withTag(getTag(resourceDescriptor))
                    .withExecutionJobId(schedule.getExecutionJobId())
                    .withBlankExecutionCount(schedule.getBlankExecutionCount())
                    .withEmpty(schedule.isEmpty())
                    .withResourceType(resourceDescriptor.getResourceType())
                    .withResourceLocationInfos(getResourceLocationInfo(resourceDescriptor));
        }

        public static IScheduledTaskDescriptor convert(final ScheduleTaskDescriptor taskDescriptor) {
            return switch (taskDescriptor.getTaskType()) {
                case FIXED -> new FixedTimeTaskDescriptor(taskDescriptor.getTaskRunTimeParam(),
                        taskDescriptor.getTaskActionParam(ScheduleTaskDescriptor.ACTION_PARAM_NAME));
                case PERIODICAL -> new PeriodicalScheduledTaskDescriptor(
                        new RegularScheduledTaskDescriptor(taskDescriptor.getTaskCronParam(ScheduleTaskDescriptor.CRON_PARAM_NAME),
                                taskDescriptor.getTaskActionParam(ScheduleTaskDescriptor.ACTION_PARAM_NAME)),
                        new RegularScheduledTaskDescriptor(taskDescriptor.getTaskCronParam(ScheduleTaskDescriptor.SECOND_CRON_PARAM_NAME),
                                taskDescriptor.getTaskActionParam(ScheduleTaskDescriptor.SECOND_ACTION_PARAM_NAME))
                );
                case REGULAR ->
                        new RegularScheduledTaskDescriptor(taskDescriptor.getTaskCronParam(ScheduleTaskDescriptor.CRON_PARAM_NAME),
                                taskDescriptor.getTaskActionParam(ScheduleTaskDescriptor.ACTION_PARAM_NAME));
                case null, default -> null;
            };
        }

        private static ScheduleResourceTag getTag(final ScheduleResourceDescriptor resourceDescriptor) {
            if (resourceDescriptor.getResourceSelectionType() != ScheduleResourceSelectionType.TAGGED) {
                return null;
            }
            return resourceDescriptor.getSelectionParamCasted();
        }

        private static Set<ScheduleResourceLocationInfo> getResourceLocationInfo(final ScheduleResourceDescriptor resourceDescriptor) {
            if (resourceDescriptor.getResourceSelectionType() != ScheduleResourceSelectionType.SPECIFIED) {
                return null;
            }
            return new HashSet<>(resourceDescriptor.getSelectionParamCasted());
        }

        public static SdkSchedule convertToSdk(final team.syndicate.entity.db.schedule.Schedule schedule) {
            final ScheduleTaskDescriptor taskDescriptor = schedule.getTaskDescriptor();
            final SdkSchedule sdkSchedule = new SdkSchedule()
                    .setCloud(SdkCloud.fromValue(schedule.getCloud()))
                    .setTenantName(schedule.getTenantDisplayName())
                    .setRegion(schedule.getRegionName())
                    .setScheduleName(schedule.getName())
                    .setPeriodical(taskDescriptor.getTaskType() == ScheduleTaskDescriptor.ScheduleTaskType.PERIODICAL)
                    .setDisplayName(schedule.getDisplayName())
                    .setDescription(schedule.getDescription())
                    .setScheduleOwner(schedule.getOwner())
                    .setSecondCrone(taskDescriptor.getTaskCronParam(ScheduleTaskDescriptor.SECOND_CRON_PARAM_NAME))
                    .setAction(schedule.getNextAction().name())
                    .setScheduleType(schedule.getType().name())
                    .setCron(taskDescriptor.getTaskCronParam(ScheduleTaskDescriptor.CRON_PARAM_NAME))
                    .setLastRun(schedule.getLastRunMillis())
                    .setNextRun(schedule.getNextRunMillis());
            populateWithResourceInfo(sdkSchedule, schedule.getResourceDescriptor());
            return sdkSchedule;
        }

        private static void populateWithResourceInfo(final SdkSchedule sdkSchedule, final ScheduleResourceDescriptor resourceDescriptor) {
            final ScheduleResourceSelectionType resourceSelectionType = resourceDescriptor.getResourceSelectionType();
            if (resourceSelectionType == ScheduleResourceSelectionType.TAGGED) {
                sdkSchedule.setTag(convertToSdk((ScheduleResourceTag) resourceDescriptor.getSelectionParam()));
            }
            if (resourceSelectionType == ScheduleResourceSelectionType.SPECIFIED) {
                if (resourceDescriptor.getResourceType() == ScheduleResourceType.PLATFORM_SERVICE) {
                    sdkSchedule.setServiceEntryId(getServiceEntryId(resourceDescriptor.getSelectionParamCasted()));
                } else {
                    sdkSchedule.setInstances(null); // todo implement
                }
            }
        }

        private static SdkResourceTag convertToSdk(final ScheduleResourceTag tag) {
            return Optional.ofNullable(tag)
                    .map(resourceTag -> new SdkResourceTag(resourceTag.getKey(), resourceTag.getValue()))
                    .orElse(null);
        }

        private static String getServiceEntryId(final Collection<ScheduleResourceLocationInfo> resourceLocationInfos) {
            return resourceLocationInfos.stream()
                    .findFirst()
                    .map(ScheduleResourceLocationInfo::getResourceId)
                    .orElse(null);
        }
    }
}
