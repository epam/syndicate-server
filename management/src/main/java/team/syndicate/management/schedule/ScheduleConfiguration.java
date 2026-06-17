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

import io.maestro3.schedule.engine.interfaces.IDbScheduleJobService;
import io.maestro3.schedule.engine.interfaces.IDbScheduleManagementService;
import io.maestro3.schedule.engine.interfaces.IScheduleRegionProvider;
import io.maestro3.schedule.engine.interfaces.IScheduleResourceService;
import io.maestro3.schedule.engine.interfaces.IScheduleTenantProvider;
import io.maestro3.schedule.engine.resource.mapper.IScheduleResourceMapper;
import io.maestro3.schedule.engine.resource.mapper.impl.ScheduleResourceMapper;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceActionProcessor;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceProcessorFactory;
import io.maestro3.schedule.engine.resource.processor.impl.ScheduleResourceProcessorFactory;
import io.maestro3.schedule.engine.service.IScheduleAnalyzer;
import io.maestro3.schedule.engine.service.IScheduleDispatcher;
import io.maestro3.schedule.engine.service.impl.ScheduleAnalyzer;
import io.maestro3.schedule.engine.service.impl.ScheduleThreadDispatcher;
import io.maestro3.schedule.engine.service.job.ScheduleJobProcessorDataExtractor;
import io.maestro3.schedule.engine.service.job.ScheduleJobProcessorDataHolder;
import io.maestro3.schedule.engine.service.job.processor.IScheduleJobProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ISyndicateExtensionService;
import team.syndicate.management.service.ITenantService;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.function.BiPredicate;

@Configuration
public class ScheduleConfiguration {

    @Bean
    public ScheduleJobProcessorDataHolder scheduleJobProcessorDataHolder() {
        return new ScheduleJobProcessorDataHolder();
    }

    @Bean
    public IScheduleAnalyzer<Schedule> scheduleAnalyzer(IDbScheduleManagementService<Schedule> scheduleManagementService,
                                                        IDbScheduleJobService<Object> jobService,
                                                        ScheduleJobProcessorDataHolder scheduleJobProcessorDataHolder) {
        final BiPredicate<Schedule, Schedule> comparator = (schedule1, schedule2) ->
                Objects.equals(schedule1.getName(), schedule2.getName())
                        && Objects.equals(schedule1.getOwner(), schedule2.getOwner())
                        && Objects.equals(schedule1.getTenantName(), schedule2.getTenantName())
                        && Objects.equals(schedule1.getRegionName(), schedule2.getRegionName());
        return new ScheduleAnalyzer<>(scheduleManagementService, jobService, scheduleJobProcessorDataHolder, comparator, Schedule.class);
    }

    @Bean
    public IScheduleResourceProcessorFactory scheduleResourceProcessorFactory(
            List<IScheduleResourceActionProcessor<?>> processors) {
        return new ScheduleResourceProcessorFactory(processors);
    }

    @Bean
    public IScheduleResourceMapper<Tenant, Region> scheduleResourceMapper(IDbScheduleManagementService<Schedule> scheduleManagementService,
                                                                          IScheduleTenantProvider<Tenant> tenantProvider,
                                                                          IScheduleRegionProvider<Tenant, Region> regionProvider,
                                                                          List<IScheduleResourceService<Tenant, Region, ?>> resourceServices) {
        return new ScheduleResourceMapper<>(scheduleManagementService, tenantProvider, regionProvider, resourceServices);
    }

    @Bean
    public ScheduleJobProcessorDataExtractor jobProcessorDataExtractor(List<IScheduleJobProcessor<?>> processors,
                                                                       ScheduleJobProcessorDataHolder scheduleJobDataHolder) {
        return new ScheduleJobProcessorDataExtractor(processors, scheduleJobDataHolder);
    }

    @Bean
    public IScheduleTenantProvider<Tenant> scheduleTenantProvider(ITenantService tenantService) {
        return scheduleEntity -> tenantService.findByName(scheduleEntity.getTenantName()).orElse(null);
    }

    @Bean
    public IScheduleRegionProvider<Tenant, Region> scheduleRegionProvider(IRegionService regionService) {
        return (scheduleEntity, tenant) -> regionService.findByName(scheduleEntity.getRegionName()).orElse(null);
    }

    @Bean
    public IScheduleDispatcher scheduleDispatcher(IScheduleResourceProcessorFactory factory) {
        return new ScheduleThreadDispatcher(Executors.newFixedThreadPool(5), factory); // todo improve
    }

    // Schedule Extension
    @Bean
    public IScheduleResourceMapper<SyndicateExtension, SyndicateExtension> scheduleExtensionResourceMapper(IDbScheduleManagementService<Schedule> scheduleManagementService,
                                                                                                           IScheduleTenantProvider<SyndicateExtension> scheduleExtensionTenantProvider,
                                                                                                           IScheduleRegionProvider<SyndicateExtension, SyndicateExtension> scheduleExtensionRegionProvider,
                                                                                                           List<IScheduleResourceService<SyndicateExtension, SyndicateExtension, ?>> resourceServices) {
        return new ScheduleResourceMapper<>(scheduleManagementService, scheduleExtensionTenantProvider,
                scheduleExtensionRegionProvider, resourceServices);
    }

    @Bean
    public IScheduleTenantProvider<SyndicateExtension> scheduleExtensionTenantProvider(ISyndicateExtensionService extensionService) {
        return scheduleEntity -> extensionService.findById(scheduleEntity.getRegionName()).orElse(null);
    }

    @Bean
    public IScheduleRegionProvider<SyndicateExtension, SyndicateExtension> scheduleExtensionRegionProvider() {
        return (scheduleEntity, extension) -> extension;
    }
}
