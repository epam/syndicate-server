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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.microsoft.bot.schema.Activity;
import com.microsoft.bot.schema.Attachment;
import com.microsoft.bot.schema.Mention;
import com.microsoft.bot.schema.TextFormatTypes;
import com.microsoft.bot.schema.teams.TeamsChannelAccount;
import team.syndicate.core.model.AadEntry;
import team.syndicate.integration.component.msteams.MsTeamsUtils;
import team.syndicate.utils.StringUtils;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Serhii Akhmetshin
 * Created: 29/05/2024
 */
public class ChatUtils {
    private static final Pattern ATTACHMENT_PATTERN = Pattern.compile("/attachments/([^/]+)/views/[a-zA-Z0-9_-]*+/?$");
    private static final SimpleModule ATTACHMENT_MODULE = new SimpleModule()
            .addDeserializer(Attachment.class, new AttachmentDeserializer());
    public static final ObjectMapper ACTIVITY_MAPPER = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .addModule(ATTACHMENT_MODULE)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)//make dates ISO-8601 strings
            .build();

    public static String extractChannelId(Activity activity) {
        return activity.getConversation().getId().split(";")[0];
    }

    public static String extractThreadId(Activity activity) {
        return activity.getConversation().getId();
    }

    public static String toJson(Activity activity) {
        try {
            return ACTIVITY_MAPPER.writeValueAsString(activity);
        } catch (JsonProcessingException e) {
            return "unknown";
        }
    }

    public static List<String> parseDays(String daysParam) {
        List<String> result = new ArrayList<>();
        if (daysParam.equals("all_week")) {
            for (DayOfWeek day : DayOfWeek.values()) {
                result.add(day.getDisplayName(TextStyle.FULL, Locale.ENGLISH).toLowerCase());
            }
        } else if (daysParam.startsWith("{") && daysParam.endsWith("}")) {
            String inner = daysParam.substring(1, daysParam.length() - 1);
            String[] split = inner.split(",");
            for (String s : split) {
                String day = s.trim();
                if (isValidDayOfWeek(day)) {
                    result.add(day.toLowerCase());
                }
            }
        } else if (isValidDayOfWeek(daysParam)) {
            result.add(daysParam.toLowerCase());
        }
        return result;
    }

    public static boolean isValidDayOfWeek(String input) {
        for (DayOfWeek day : DayOfWeek.values()) {
            if (input.equalsIgnoreCase(day.getDisplayName(TextStyle.FULL, Locale.ENGLISH))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Normalizes an email address by removing any subaddressing (the part after '+') in the local part.
     * Example: 'user+id@domain.com' -> 'user@domain.com'
     */
    public static String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            String localPart = email.substring(0, atIndex);
            String domain = email.substring(atIndex);
            int plusIndex = localPart.indexOf('+');
            if (plusIndex > -1) {
                localPart = localPart.substring(0, plusIndex);
            }
            return localPart + domain;
        }
        return email;
    }

    public static String convertImageToDataUrl(byte[] image, String mimeType) {
        String base64Data = Base64.getEncoder().encodeToString(image);
        return "data:" + mimeType + ";base64," + base64Data;
    }

    public static String extractImageNameFromTeamsAttachment(Attachment attachment) {
        if (StringUtils.isNotBlank(attachment.getName())) {
            return attachment.getName();
        }
        String contentUrl = attachment.getContentUrl();
        if (StringUtils.isBlank(contentUrl)) {
            return "image";
        }
        Matcher matcher = ATTACHMENT_PATTERN.matcher(contentUrl);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "image";
    }

    public static String fillMsgUrl(Activity dto) throws Exception {
        String id = dto.getConversation().getId();
        String[] parts = id.split(";messageid=");
        return MsTeamsUtils.buildMsgUrl(parts[0], parts[1]);
    }

    public static Activity attachMention(Activity activity, AadEntry modificator) {
        if (modificator == null) {
            return activity;
        }

        TeamsChannelAccount mentioned = new TeamsChannelAccount();
        String teamsId = modificator.getId();
        String displayName = modificator.getName();

        mentioned.setId(teamsId);
        mentioned.setAadObjectId(modificator.getAadId());
        mentioned.setName(displayName);

        Mention mention = new Mention();
        mention.setMentioned(mentioned);
        mention.setText("<at>" + displayName + "</at>");

        String original = Optional.ofNullable(activity.getText()).orElse("");
        String withAt = mention.getText() + (original.isBlank() ? "" : " " + original);

        activity.setTextFormat(TextFormatTypes.XML);
        activity.setText(withAt);

        activity.setMentions(List.of(mention));
        return activity;
    }
}
