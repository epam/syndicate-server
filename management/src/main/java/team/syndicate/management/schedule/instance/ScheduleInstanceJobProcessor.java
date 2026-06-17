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

package team.syndicate.management.schedule.instance;

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.schedule.engine.interfaces.IDbScheduleManagementService;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.resource.mapper.IScheduleResourceMapper;
import io.maestro3.schedule.engine.service.IScheduleAnalyzer;
import io.maestro3.schedule.engine.service.IScheduleDispatcher;
import io.maestro3.schedule.engine.service.job.processor.impl.ScheduleListInvocationJobProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.schedule.Schedule;
import team.syndicate.entity.db.schedule.ScheduleResourceType;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.conversion.Converter;

import java.util.Collection;
import java.util.List;

@Component
public class ScheduleInstanceJobProcessor
        extends ScheduleListInvocationJobProcessor<Tenant, Region, List<Schedule>, Schedule, ScheduleInstance> {

    private static final Logger LOG = LoggerFactory.getLogger(ScheduleInstanceJobProcessor.class);
    private static final IJobDefinition<List<Schedule>> INSTANCE_SCHEDULE_JOB_DEFINITION = new IJobDefinition<>() {
        @Override
        public String getProcessorType() {
            return "INSTANCE_LIST_SCHEDULE_INVOCATION";
        }

        @Override
        public TypeReference<List<Schedule>> getClassReference() {
            return new TypeReference<>() {};
        }
    };

    @Autowired
    public ScheduleInstanceJobProcessor(IDbScheduleManagementService<Schedule> managementService,
                                        IScheduleAnalyzer<Schedule> analyzer,
                                        IScheduleResourceMapper<Tenant, Region> resourceMapper,
                                        IScheduleDispatcher dispatcher) {
        super(managementService, analyzer, resourceMapper, dispatcher,
                INSTANCE_SCHEDULE_JOB_DEFINITION, ScheduleResourceType.INSTANCE);
    }

    @Override
    protected List<ScheduleEntity<Schedule>> convert(final List<Schedule> schedules) {
        return schedules.stream()
                .map(Converter.Schedule::convert)
                .toList();
    }

    @Override
    protected boolean onEmptySchedule(final Tenant tenant, final ScheduleEntity<Schedule> schedule) {
        return false;
    }

    @Override
    protected void onScheduleInvocation(final Tenant tenant,
                                        final ScheduleEntity<Schedule> schedule,
                                        final Collection<ScheduleInstance> resources) {
        // do nothing
    }

    @Override
    protected Logger getLogger() {
        return LOG;
    }
}
