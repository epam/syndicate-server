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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.UserDataDto;
import team.syndicate.core.service.IExternalUserInfoProvider;
import team.syndicate.core.service.IExternalUserInformationAggregator;
import team.syndicate.utils.CollectionUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Serhii Akhmetshin
 * Created: 05/02/2025
 */
@Service
public class ExternalUserInformationAggregator implements IExternalUserInformationAggregator {
    private static final Logger LOG = LoggerFactory.getLogger(ExternalUserInformationAggregator.class);

    private final List<IExternalUserInfoProvider> providers;

    @Autowired
    public ExternalUserInformationAggregator(List<IExternalUserInfoProvider> providers) {
        this.providers = providers;
    }

    @Override
    public Map<String, String> provideInfo(UserDataDto dto) {
        if (CollectionUtils.isEmpty(providers)) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new HashMap<>();
        for (IExternalUserInfoProvider provider : providers) {
            try {
                Map<String, String> providerData = provider.provideInfo(dto);
                result.putAll(providerData);
            } catch (Exception exception) {
                LOG.error("Failed to extract user data for {}", dto.toString());
            }
        }
        return result;
    }
}
