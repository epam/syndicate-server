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

package team.syndicate.management.schedule;

import io.maestro3.schedule.engine.model.ScheduleType;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceTag;
import org.springframework.scheduling.support.CronExpression;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.schedule.ScheduleAction;
import team.syndicate.entity.db.schedule.ScheduleResourceDescriptor;
import team.syndicate.entity.db.schedule.ScheduleResourceSelectionType;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.entity.db.schedule.ScheduleTaskDescriptor;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.schedule.ExtensionScheduleResourceInfo;
import team.syndicate.entity.schedule.params.CreateScheduleParams;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.schedule.InvalidScheduleConfigurationException;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class ScheduleValidator {

    private static final Pattern SCHEDULE_NAME_PATTERN = Pattern.compile("^[\\.\\-_A-Za-z0-9]{0,50}$");
    private static final Pattern CUSTOM_SCHEDULE_NAME_PATTERN = Pattern.compile("^[\\.\\-_A-Za-z0-9]*$");
    private static final Pattern SCHEDULE_DESCRIPTION_PATTERN = Pattern.compile("^[:=a-zA-Z0-9\\. @;,*?_-]{0,50}$");
    private static final String INVALID_TASK_DESCRIPTOR_ERROR = "Invalid schedule task description";
    private static final Map<ScheduleResourceType, Collection<ScheduleAction>> DEFAULT_INSTANCE_ALLOWED_ACTIONS =
            Collections.singletonMap(ScheduleResourceType.INSTANCE, Set.of(ScheduleAction.STOP, ScheduleAction.START));
    private static final Collection<ScheduleTaskDescriptor.ScheduleTaskType> DEFAULT_INSTANCE_ALLOWED_TASK_TYPES =
            Set.of(ScheduleTaskDescriptor.ScheduleTaskType.PERIODICAL, ScheduleTaskDescriptor.ScheduleTaskType.REGULAR);
    private static final Map<ScheduleType, ScheduleTypeDescription> ALLOWED_CONFIGURATIONS = Map.of(
            ScheduleType.MY_RESOURCES_IN_REGION, new ScheduleTypeDescription(
                    DEFAULT_INSTANCE_ALLOWED_ACTIONS, DEFAULT_INSTANCE_ALLOWED_TASK_TYPES,
                    ScheduleResourceSelectionType.ALL, true),
            ScheduleType.RESOURCES_IN_REGION, new ScheduleTypeDescription(
                    DEFAULT_INSTANCE_ALLOWED_ACTIONS, DEFAULT_INSTANCE_ALLOWED_TASK_TYPES,
                    ScheduleResourceSelectionType.ALL, true),
            ScheduleType.MY_RESOURCES_WITH_TAG, new ScheduleTypeDescription(
                    DEFAULT_INSTANCE_ALLOWED_ACTIONS, DEFAULT_INSTANCE_ALLOWED_TASK_TYPES,
                    ScheduleResourceSelectionType.TAGGED, true),
            ScheduleType.RESOURCES_WITH_TAG, new ScheduleTypeDescription(
                    DEFAULT_INSTANCE_ALLOWED_ACTIONS, DEFAULT_INSTANCE_ALLOWED_TASK_TYPES,
                    ScheduleResourceSelectionType.TAGGED, true),
            ScheduleType.EXPIRATION, new ScheduleTypeDescription(
                    Map.of(
                            ScheduleResourceType.INSTANCE, Set.of(ScheduleAction.STOP, ScheduleAction.DESTROY),
                            ScheduleResourceType.PLATFORM_SERVICE, Collections.singleton(ScheduleAction.DESTROY),
                            ScheduleResourceType.EXTENSION_RESOURCE, Collections.singleton(ScheduleAction.DESTROY)
                    ),
                    Collections.singleton(ScheduleTaskDescriptor.ScheduleTaskType.FIXED),
                    ScheduleResourceSelectionType.SPECIFIED, false),
            ScheduleType.EXCLUSION, new ScheduleTypeDescription(
                    Collections.singletonMap(ScheduleResourceType.INSTANCE, Collections.emptyList()),
                    Collections.singleton(ScheduleTaskDescriptor.ScheduleTaskType.NONE),
                    ScheduleResourceSelectionType.SPECIFIED, true),
            ScheduleType.SPECIFIED_RESOURCES, new ScheduleTypeDescription(
                    DEFAULT_INSTANCE_ALLOWED_ACTIONS, DEFAULT_INSTANCE_ALLOWED_TASK_TYPES,
                    ScheduleResourceSelectionType.SPECIFIED, true)
    );

    private ScheduleValidator() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static Schedule validateScheduleConfiguration(final CreateScheduleParams params,
                                                         final SyndicateExtension extension) {
        final Schedule schedule = new Schedule()
                .withTenantName(extension.getExtensionId().toUpperCase())
                .withTenantDisplayName(extension.getExtensionId())
                .withRegionName(extension.getExtensionId())
                .withCloud(extension.getExtensionId());
        validateScheduleConfiguration(params, schedule);
        return schedule;
    }

    public static Schedule validateScheduleConfiguration(final CreateScheduleParams params,
                                                         final Tenant tenant,
                                                         final Region region) {
        final Schedule schedule = new Schedule()
                .withTenantName(tenant.getName())
                .withTenantDisplayName(tenant.getDisplayName())
                .withRegionName(region.getName())
                .withCloud(region.getCloud());
        validateScheduleConfiguration(params, schedule);
        return schedule;
    }

    private static void validateScheduleConfiguration(final CreateScheduleParams params,
                                                         final Schedule rawSchedule) {
        final ScheduleType type = Converter.Schedule.convert(params.getType());
        if (type == null) {
            throw new InvalidScheduleConfigurationException("Unknown schedule type: " + params.getType());
        }
        final String scheduleName = params.getName();
        if (params.isPublicCreation()) {
            validateScheduleName(scheduleName, type);
            validateViaPattern(params.getDescription(), SCHEDULE_DESCRIPTION_PATTERN, "Please, check and enter the correct schedule description");
        }
        if (!type.isCanBePeriodical() && params.isPeriodical()) {
            throw new InvalidScheduleConfigurationException(String.format("Schedule type %s can not be periodical", type));
        }
        final ScheduleTypeDescription allowedConfiguration = ALLOWED_CONFIGURATIONS.get(type);
        if (!allowedConfiguration.directCreationAllowed() && params.isPublicCreation()) {
            throw new InvalidScheduleConfigurationException(String.format("Schedule direct creation with type %s is not allowed", type));
        }
        final ScheduleTaskDescriptor taskDescriptor = buildTaskDescriptor(params);
        if (!allowedConfiguration.allowedTaskTypes().contains(taskDescriptor.getTaskType())) {
            throw new InvalidScheduleConfigurationException(String.format("Schedule type %s can not be used for %s task type",
                    type, taskDescriptor.getTaskType()));
        }
        final ScheduleResourceDescriptor resourceDescriptor = resolveResourceDescriptor(params);
        if (allowedConfiguration.allowedResourceSelectionType() != resourceDescriptor.getResourceSelectionType()) {
            throw new InvalidScheduleConfigurationException(String.format("Schedule resource selection type %s can not be used in %s schedule",
                    resourceDescriptor.getResourceSelectionType(), type));
        }
        final ScheduleResourceType resourceType = resourceDescriptor.getResourceType();
        final Collection<ScheduleAction> allowedActions = allowedConfiguration.allowedActionsByResourceType().get(resourceType);
        if (CollectionUtils.isEmpty(allowedActions)) {
            throw new InvalidScheduleConfigurationException(String.format("Schedule type %s can not be used for %s resource type",
                    type, resourceType));
        }
        taskDescriptor.getTaskActions().forEach(taskAction -> {
            if (!allowedActions.contains(taskAction)) {
                throw new InvalidScheduleConfigurationException(String.format("Action %s can not be used for %s resource type in %s schedule",
                        taskAction, resourceType, type));
            }
        });
        buildSchedule(rawSchedule, params, type, taskDescriptor, resourceDescriptor);
    }

    private static void validateScheduleName(final String scheduleDisplayName, final ScheduleType scheduleType) {
        final Pattern validationPattern = scheduleType == ScheduleType.EXCLUSION ? CUSTOM_SCHEDULE_NAME_PATTERN : SCHEDULE_NAME_PATTERN;
        validateViaPattern(scheduleDisplayName, validationPattern, "Please, check and enter the correct schedule name");
    }

    private static void validateViaPattern(final String toValidate, final Pattern pattern, final String errorMessage) {
        final Matcher matcher = pattern.matcher(toValidate);
        if (!matcher.matches()) {
            throw new InvalidScheduleConfigurationException(errorMessage);
        }
    }

    private static ScheduleResourceDescriptor resolveResourceDescriptor(final CreateScheduleParams params) {
        final ScheduleResourceType resourceType = resolveResourceType(params);
        final boolean tagSpecified = params.getTag() != null;
        final boolean serviceIdSpecified = StringUtils.isNotBlank(params.getServiceEntryId());
        final boolean instancesSpecified = CollectionUtils.isNotEmpty(params.getInstances());
        final boolean extensionResourceSpecified = params.getExtensionScheduleResourceInfo() != null;
        final long count = Stream.of(tagSpecified, serviceIdSpecified, instancesSpecified)
                .filter(Boolean.TRUE::equals)
                .count();
        if (count > 1) {
            throw new InvalidScheduleConfigurationException("Invalid resource info");
        }
        if (extensionResourceSpecified) {
            final ExtensionScheduleResourceInfo extensionScheduleResourceInfo = params.getExtensionScheduleResourceInfo();
            final ScheduleResourceLocationInfo locationInfo = new ScheduleResourceLocationInfo(
                    extensionScheduleResourceInfo.resourceId(),
                    Collections.singletonMap("resourceType", extensionScheduleResourceInfo.extensionResourceType()));
            return ScheduleResourceDescriptor.specified(ScheduleResourceType.EXTENSION_RESOURCE, Collections.singleton(locationInfo));
        }
        if (tagSpecified) {
            final CreateScheduleParams.ScheduleResourceTag tag = params.getTag();
            return ScheduleResourceDescriptor.tagged(resourceType, new ScheduleResourceTag(tag.getKey(), tag.getValue()));
        }
        if (serviceIdSpecified) {
            return ScheduleResourceDescriptor.specified(resourceType,
                    Collections.singleton(new ScheduleResourceLocationInfo(params.getServiceEntryId(), Collections.emptyMap())));
        }
        if (instancesSpecified) {
            final List<ScheduleResourceLocationInfo> instanceLocationInfos = params.getInstances().stream()
                    .map(instanceId -> new ScheduleResourceLocationInfo(instanceId, Collections.emptyMap()))
                    .toList();
            return ScheduleResourceDescriptor.specified(resourceType, instanceLocationInfos);
        }
        return ScheduleResourceDescriptor.all(resourceType);
    }

    private static ScheduleResourceType resolveResourceType(final CreateScheduleParams params) {
        boolean serviceIdSpecified = StringUtils.isNotBlank(params.getServiceEntryId());
        boolean instancesSpecified = CollectionUtils.isNotEmpty(params.getInstances());
        if (serviceIdSpecified && instancesSpecified) {
            throw new InvalidScheduleConfigurationException("Invalid resource info");
        }
        if (serviceIdSpecified) {
            return ScheduleResourceType.PLATFORM_SERVICE;
        }
        return ScheduleResourceType.INSTANCE;
    }

    private static ScheduleTaskDescriptor buildTaskDescriptor(final CreateScheduleParams params) {
        if (params.getNextRun() != null) {
            InvalidScheduleConfigurationException.assertIsNull(INVALID_TASK_DESCRIPTOR_ERROR,
                    params.getCron(), params.getSecondCron(), params.getSecondAction());
            return ScheduleTaskDescriptor.fixed(params.getNextRun(), convertScheduleAction(params.getAction()));
        }
        if (StringUtils.isNotBlank(params.getSecondCron())) {
            InvalidScheduleConfigurationException.assertIsNull(INVALID_TASK_DESCRIPTOR_ERROR, params.getNextRun());
            validateCronExpression(params.getCron());
            validateCronExpression(params.getSecondCron());
            return ScheduleTaskDescriptor.periodical(params.getCron(), convertScheduleAction(params.getAction()),
                    params.getSecondCron(), convertScheduleAction(params.getSecondAction()));
        }
        if (StringUtils.isNotBlank(params.getCron())) {
            InvalidScheduleConfigurationException.assertIsNull(INVALID_TASK_DESCRIPTOR_ERROR,
                    params.getNextRun(), params.getSecondCron(), params.getSecondAction());
            validateCronExpression(params.getCron());
            return ScheduleTaskDescriptor.regular(params.getCron(), convertScheduleAction(params.getAction()));
        }
        InvalidScheduleConfigurationException.assertIsNull(INVALID_TASK_DESCRIPTOR_ERROR, params.getAction(), params.getSecondAction());
        return ScheduleTaskDescriptor.none();
    }

    private static void validateCronExpression(final String cronExpression) {
        if (!CronExpression.isValidExpression(cronExpression)) {
            throw new InvalidScheduleConfigurationException("Invalid cron format. Cron expression must contain these parameters separated by spaces: " +
                    "minutes, hours, days of month, months, and days of weeks.");
        }
    }

    private static ScheduleAction convertScheduleAction(final String actionName) {
        return ScheduleAction.fromName(actionName)
                .orElseThrow(() -> new InvalidScheduleConfigurationException("Unknown schedule action: " + actionName));
    }

    private static void buildSchedule(final Schedule rawSchedule,
                                      final CreateScheduleParams params,
                                      final ScheduleType type,
                                      final ScheduleTaskDescriptor taskDescriptor,
                                      final ScheduleResourceDescriptor resourceDescriptor) {
        rawSchedule.withName(params.getName())
                .withDisplayName(params.getName())
                .withDescription(params.getDescription())
                .withTaskDescriptor(taskDescriptor)
                .withType(type)
                .withOwner(params.getOwner())
                .withResourceDescriptor(resourceDescriptor);
    }

    public record ScheduleTypeDescription(
            Map<ScheduleResourceType, Collection<ScheduleAction>> allowedActionsByResourceType,
            Collection<ScheduleTaskDescriptor.ScheduleTaskType> allowedTaskTypes,
            ScheduleResourceSelectionType allowedResourceSelectionType, boolean directCreationAllowed) {}
}
