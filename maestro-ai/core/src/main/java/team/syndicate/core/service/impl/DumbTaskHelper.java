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

import org.apache.commons.text.similarity.FuzzyScore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.Selection;
import team.syndicate.core.model.TaskInformation;
import team.syndicate.core.service.ITaskHelper;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author Serhii Akhmetshin
 * Created: 04/08/2025
 */
@Service
public class DumbTaskHelper implements ITaskHelper {
    private final String botName;

    @Autowired
    public DumbTaskHelper(@Value("${ms.teams.bot.name}") String botName) {
        this.botName = botName;
    }

    @Override
    public Selection identifyTask(String rawInput, List<TaskInformation> taskInformations) {
        String msg = normalise(rawInput.replace(botName, ""));

        String type = detectListType(msg, taskInformations);
        Integer num = detectNumber(msg);

        if (type != null && num != null) {
            return taskInformations.stream().filter(t -> type.equals(t.getType()) && t.getNumber().equals(num)).findFirst().map(t -> new Selection(t, false, null)).orElse(new Selection(null, true, "unknown task number"));
        }
        if (num != null) {
            List<TaskInformation> matches = taskInformations.stream().filter(t -> t.getNumber().equals(num)).toList();
            if (matches.size() == 1) {
                return new Selection(matches.getFirst(), false, null);
            }
            return new Selection(null, true, "unknown task type");
        }
        TaskInformation fuzzy = fuzzyMatch(msg, type, 25, taskInformations);
        if (fuzzy != null) {
            return new Selection(fuzzy, false, null);
        }
        return new Selection(null, true, "could not identify the task");
    }

    private String normalise(String s) {
        return s.trim();
    }

    private String detectListType(String msg, List<TaskInformation> tasks) {
        Set<String> types = tasks.stream().map(t -> t.getType().toLowerCase(Locale.ROOT)).collect(Collectors.toSet());

        for (String type : types) {
            Pattern p = Pattern.compile("\\b" + Pattern.quote(type) + "\\b");
            if (p.matcher(msg).find()) {
                return type;
            }
        }
        return null;
    }

    private Integer detectNumber(String msg) {
        Matcher m = Pattern.compile("\\btask\\s*(\\d{1,2})\\b").matcher(msg);
        return m.find() ? Integer.valueOf(m.group(1)) : null;
    }

    private TaskInformation fuzzyMatch(String msg, String forcedType, int cutoff, List<TaskInformation> tasks) {
        FuzzyScore scorer = new FuzzyScore(Locale.ENGLISH);
        TaskInformation best = null;
        int bestScore = -1;

        for (TaskInformation t : tasks) {
            if (forcedType != null && !forcedType.equals(t.getType())) {
                continue;
            }
            int score = scorer.fuzzyScore(t.getName().toLowerCase(), msg);
            if (score > bestScore) {
                best = t;
                bestScore = score;
            }
        }
        return bestScore >= cutoff ? best : null;
    }
}
