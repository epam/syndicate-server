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

package team.syndicate.core.command.impl;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.CommandEnum;
import team.syndicate.core.command.ICommand;
import team.syndicate.core.command.exception.DataException;
import team.syndicate.core.dao.ChannelDao;
import team.syndicate.core.model.Channel;
import team.syndicate.core.model.ChatRequest;
import team.syndicate.core.model.ChatResponse;
import team.syndicate.core.model.TeamsResponse;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.dao.repository.ICourseDao;
import team.syndicate.entity.db.course.Course;

import java.util.Collection;
import java.util.Optional;

@Service
public class GetCoursesCommand implements ICommand {

    private static final Logger LOG = LoggerFactory.getLogger(GetCoursesCommand.class);

    private final ChannelDao channelDao;
    private final ICourseDao courseDao;

    @Autowired
    public GetCoursesCommand(ChannelDao channelDao, ICourseDao courseDao) {
        this.courseDao = courseDao;
        this.channelDao = channelDao;
    }

    @Override
    public ChatResponse process(ChatRequest dto) {
        String message = dto.getMessage();
        String[] split = message.split(CommandEnum.GET_COURSES.getAlias());
        if (split.length >= 2) {
            return TeamsResponse.botMessage("Bad request. Usage: " + CommandEnum.GET_COURSES.getExample());
        }

        String targetChannelId = ChatUtils.extractChannelId(dto.getActivity());
        Optional<Channel> supportOptional = channelDao.findById(targetChannelId);
        if (supportOptional.isEmpty()) {
            return TeamsResponse.botMessage("Courses can be received only from support channel");
        }

        try {
            Collection<Course> all = courseDao.findAll();
            String responseMessage = buildCoursesListMessage(all);
            return TeamsResponse.botMessage(responseMessage);

        } catch (DataException ex) {
            LOG.error("Error retrieving courses: {}", ex.getMessage(), ex);
            return TeamsResponse.botMessage("Failed to retrieve courses. Please try again later.");
        }
    }

    private String buildCoursesListMessage(Collection<Course> courses) {
        if (courses.isEmpty()) {
            return "No courses found.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Found ")
                .append(courses.size())
                .append(" course(s):\n\n");

        // Table header
        sb.append("| Course ID | Name |\n");
        sb.append("|----------|--------|\n");

        for (Course course : courses) {
            sb.append("| ")
                    .append(course.getId())
                    .append(" | ")
                    .append(course.getName())
                    .append(" |\n");
        }

        return sb.toString().trim();
    }

    @Override
    public CommandEnum getType() {
        return CommandEnum.GET_COURSES;
    }
}
