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

package team.syndicate.core.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

/**
 * @author Serhii Akhmetshin
 * Created: 08/08/2025
 */
public class TimezoneUtils {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public static String toUtc(String hhmm, ZoneId userZone, DayOfWeek dow) {
        LocalTime lt = LocalTime.parse(hhmm);
        LocalDate baseDate = LocalDate.now(userZone)
                .with(TemporalAdjusters.nextOrSame(dow));
        ZonedDateTime zdt = ZonedDateTime.of(baseDate, lt, userZone)
                .withZoneSameInstant(ZoneOffset.UTC);
        return zdt.format(TIME_FMT);
    }

    public static String toLocal(String utcHhmm, ZoneId userZone, DayOfWeek dow) {
        LocalTime lt = LocalTime.parse(utcHhmm);
        LocalDate baseDate = LocalDate.now(ZoneOffset.UTC)
                .with(TemporalAdjusters.nextOrSame(dow));
        ZonedDateTime zdt = ZonedDateTime.of(baseDate, lt, ZoneOffset.UTC)
                .withZoneSameInstant(userZone);
        return zdt.format(TIME_FMT);
    }
}
