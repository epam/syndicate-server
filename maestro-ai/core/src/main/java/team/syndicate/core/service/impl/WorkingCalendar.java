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

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.dao.WorkCalendarDayDao;
import team.syndicate.core.model.WorkCalendarDay;
import team.syndicate.core.service.IWorkingCalendar;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ExecutionException;

/**
 * @author Serhii Akhmetshin
 * Created: 08/08/2025
 */
@Service
public class WorkingCalendar implements IWorkingCalendar {
    private final WorkCalendarDayDao dao;

    private final Set<DayOfWeek> defaultWorking = EnumSet.of(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY);

    private static final Cache<LocalDate, Boolean> CACHE = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofHours(1))
            .maximumSize(20)
            .build();

    @Autowired
    public WorkingCalendar(WorkCalendarDayDao dao) {
        this.dao = dao;
    }


    @Override
    public long workingHoursBetween(long startEpochMilli, long endEpochMilli) {
        if (endEpochMilli <= startEpochMilli) {
            return 0;
        }

        ZonedDateTime start = Instant.ofEpochMilli(startEpochMilli).atZone(ZoneOffset.UTC);
        ZonedDateTime end = Instant.ofEpochMilli(endEpochMilli).atZone(ZoneOffset.UTC);

        long hours = 0;
        ZonedDateTime cursor = start;

        while (cursor.isBefore(end)) {
            if (isWorkingDay(cursor.toLocalDate())) {
                ZonedDateTime next = cursor.plusHours(1);
                ZonedDateTime bound = next.isAfter(end) ? end : next;
                hours += Duration.between(cursor, bound).toHours();
            }
            cursor = cursor.plusHours(1);
        }
        return hours;
    }

    private boolean isWorkingDay(LocalDate date) {
        try {
            return CACHE.get(date, () ->
                    dao.findByDate(date)
                            .map(WorkCalendarDay::isWorking)
                            .orElse(defaultWorking.contains(date.getDayOfWeek())));
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}
