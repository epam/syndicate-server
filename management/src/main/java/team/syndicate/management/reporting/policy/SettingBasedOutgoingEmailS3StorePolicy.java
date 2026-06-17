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

package team.syndicate.management.reporting.policy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.stereotype.Service;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.reporting.policy.OutgoingEmailS3StorePolicy;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class SettingBasedOutgoingEmailS3StorePolicy implements OutgoingEmailS3StorePolicy {

    private static final TypeReference<List<String>> LIST_REF = new TypeReference<>() { };
    private static final String CACHE_KEY = "ALLOW";

    private final ISettingService settingService;
    private final Cache<String, Set<String>> cache = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(5))
            .build();

    public SettingBasedOutgoingEmailS3StorePolicy(ISettingService settingService) {
        this.settingService = settingService;
    }

    @Override
    public boolean allow(String senderEmail) {
        if (senderEmail == null || senderEmail.isBlank()) {
            return false;
        }
        String normalizedSender = senderEmail.toLowerCase(Locale.ROOT).trim();
        try {
            Set<String> allow = cache.get(CACHE_KEY, this::loadAllowList);
            return allow.contains(normalizedSender);
        } catch (ExecutionException e) {
            return false;
        }
    }

    private Set<String> loadAllowList() {
        return settingService
                .getValue(SettingConstants.SAVING_OUTGOING_EMAILS_TO_S3_FOR_EMAILS, LIST_REF)
                .map(list -> list.stream()
                        .filter(Objects::nonNull)
                        .map(s -> s.toLowerCase(Locale.ROOT).trim())
                        .collect(Collectors.toSet()))
                .orElse(Set.of());
    }
}
