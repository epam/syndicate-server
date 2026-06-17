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

package team.syndicate.core.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import team.syndicate.core.model.AadEntry;
import team.syndicate.core.model.Shift;
import team.syndicate.core.model.SupportSchedule;
import team.syndicate.dao.mongodb.BaseDao;

import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * @author Serhii Akhmetshin
 * Created: 13/02/2025
 */
@Component
public class SupportScheduleDao extends BaseDao<SupportSchedule> {

    @Autowired
    public SupportScheduleDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, SupportSchedule.class);
    }

    public Set<AadEntry> getCurrentSupport(String channel) {
        ZonedDateTime nowUtc = ZonedDateTime.now(ZoneOffset.UTC);
        String dayOfWeek = nowUtc.getDayOfWeek().name().toLowerCase();
        Optional<SupportSchedule> scheduleOptional = findById(dayOfWeek);
        if (scheduleOptional.isEmpty()) {
            return Set.of();
        }
        SupportSchedule schedule = scheduleOptional.get();

        LocalTime currentTime = nowUtc.toLocalTime();
        Set<AadEntry> entries = new HashSet<>();
        for (Shift shift : schedule.getShifts()) {
            if (!currentTime.isBefore(LocalTime.parse(shift.getStart())) && currentTime.isBefore(LocalTime.parse(shift.getEnd()))) {
                if (channel.equalsIgnoreCase(shift.getChannel())) {
                    entries.addAll(shift.getSupportAgents());
                }
            }
        }
        return entries;
    }
}
