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

package team.syndicate.dao.mongodb.config;

import org.bson.Document;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.CustomMongoDbConverter;
import team.syndicate.entity.db.schedule.ScheduleResourceDescriptor;
import team.syndicate.entity.db.schedule.ScheduleTaskDescriptor;
import team.syndicate.utils.JsonUtils;

@Configuration
public class CustomConverters {

    @Component
    @ReadingConverter
    public static class JacksonScheduleResourceDescriptorConverter implements CustomMongoDbConverter<Document, ScheduleResourceDescriptor> {
        @Override
        public ScheduleResourceDescriptor convert(Document source) {
            return JsonUtils.parseJson(source.toJson(), ScheduleResourceDescriptor.class);
        }
    }

    @Component
    @ReadingConverter
    public static class JacksonScheduleTaskDescriptorConverter implements CustomMongoDbConverter<Document, ScheduleTaskDescriptor> {
        @Override
        public ScheduleTaskDescriptor convert(Document source) {
            return JsonUtils.parseJson(source.toJson(), ScheduleTaskDescriptor.class);
        }
    }
}
