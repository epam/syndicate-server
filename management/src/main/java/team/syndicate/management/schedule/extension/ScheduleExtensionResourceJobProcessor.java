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

package team.syndicate.management.schedule.extension;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.schedule.engine.interfaces.IDbScheduleManagementService;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.resource.mapper.IScheduleResourceMapper;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceProcessorFactory;
import io.maestro3.schedule.engine.service.IScheduleAnalyzer;
import io.maestro3.schedule.engine.service.job.processor.impl.ScheduleSingleInvocationJobProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.extension.SyndicateExtension;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.management.conversion.Converter;

import java.util.Collection;

@Component
public class ScheduleExtensionResourceJobProcessor extends ScheduleSingleInvocationJobProcessor<SyndicateExtension, SyndicateExtension, Schedule, Schedule, ScheduleExtensionResource> {

    private static final Logger LOG = LoggerFactory.getLogger(ScheduleExtensionResourceJobProcessor.class);

    private static final IJobDefinition<Schedule> SCHEDULE_INVOCATION_JOB_DEFINITION = new IJobDefinition<>() {
        @Override
        public String getProcessorType() {
            return "SCHEDULE_EXTENSION_INVOCATION";
        }

        @Override
        public TypeReference<Schedule> getClassReference() {
            return new TypeReference<>() {};
        }
    };

    @Autowired
    public ScheduleExtensionResourceJobProcessor(IScheduleResourceMapper<SyndicateExtension, SyndicateExtension> resourceMapper,
                                                 IDbScheduleManagementService<Schedule> managementService,
                                                 IScheduleAnalyzer<Schedule> analyzer,
                                                 IScheduleResourceProcessorFactory processorFactory) {
        super(resourceMapper, managementService, analyzer, processorFactory, SCHEDULE_INVOCATION_JOB_DEFINITION, ScheduleResourceType.EXTENSION_RESOURCE);
    }

    @Override
    protected ScheduleEntity<Schedule> convert(Schedule schedule) {
        return Converter.Schedule.convert(schedule);
    }

    @Override
    protected boolean onEmptySchedule(SyndicateExtension extension, ScheduleEntity<Schedule> scheduleEntity) throws Exception {
        return false;
    }

    @Override
    protected void onScheduleInvocation(SyndicateExtension extension, ScheduleEntity<Schedule> scheduleEntity, Collection<ScheduleExtensionResource> collection) throws Exception {
        // do nothing
    }

    @Override
    protected Logger getLogger() {
        return LOG;
    }
}
