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

package team.syndicate.external.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.UserDataDto;
import team.syndicate.core.service.IExternalUserInfoProvider;
import team.syndicate.core.utils.AiConstants;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * @author Serhii Akhmetshin
 * Created: 05/02/2025
 */
@Service
public class ExternalUserService implements IExternalUserInfoProvider {
    private static final Logger LOG = LoggerFactory.getLogger(ExternalUserService.class);
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    private final ISettingService settingService;
    private final MongoTemplate template;


    @Autowired
    public ExternalUserService(ISettingService settingService,
                               @Qualifier("epMongoTemplate") MongoTemplate template) {
        this.settingService = settingService;
        this.template = template;
    }

    @Override
    public Map<String, String> provideInfo(UserDataDto dto) {
        String email = dto.email();
        if (isEmailNotValid(email)) {
            email = tryToEmailify(email);
            if (isEmailNotValid(email)) {
                LOG.warn("Failed to get email from user dto. Received email {}", email);
                return Collections.emptyMap();
            }
        }
        final Criteria searchCriteria = Criteria.where("email").in(email);
        Map user = template.findOne(Query.query(searchCriteria), Map.class, "Users");
        if (user == null) {
            return Collections.emptyMap();
        }
        Map<String, String> runParent = (Map<String, String>) user.get("run_parent");
        if (runParent == null || runParent.isEmpty()){
            return Collections.emptyMap();
        }
        return Map.of(AiConstants.RUN_IDS, String.join(", ", runParent.keySet()));
    }

    private String tryToEmailify(String email) {
        if (email == null) {
            return "";
        }
        Optional<String> domain = settingService.getValue(SettingConstants.SUPPORT_EMAIL_DOMAIN);
        return domain.map(s -> email.replace(" ", "_").toLowerCase() + "@" + s)
                .orElse("");
    }


    private boolean isEmailNotValid(String email) {
        if (email == null) {
            return true;
        }
        return !EMAIL_PATTERN.matcher(email).matches();
    }
}
