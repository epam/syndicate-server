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

package team.syndicate.management.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.IPrivateAgentDao;
import team.syndicate.entity.db.agent.PrivateAgentInfo;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.service.IPrivateAgentService;
import team.syndicate.utils.Asserts;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class PrivateAgentService implements IPrivateAgentService {

    private final IPrivateAgentDao dao;

    @Autowired
    public PrivateAgentService(IPrivateAgentDao dao) {
        this.dao = dao;
    }

    @Override
    public void save(PrivateAgentInfo privateAgentInfo) {
        Asserts.notNull(privateAgentInfo, "privateAgentInfo");

        dao.save(privateAgentInfo);
    }

    @Override
    public void update(PrivateAgentInfo privateAgentInfo) {
        Asserts.notNull(privateAgentInfo, "privateAgentInfo");
        String agentId = privateAgentInfo.getAgentId();
        Asserts.notBlank(agentId, "agentId");
        Map<String, Object> fieldsToUpdate = Map.of("info", privateAgentInfo.getInfo());
        dao.update(agentId, fieldsToUpdate);
    }

    @Override
    public Optional<PrivateAgentInfo> findByAgentId(String agentId) {
        Asserts.notBlank(agentId, "agentId");

        return dao.findByAgentId(agentId);
    }

    @Override
    public boolean isAgentExist(final String agentId) {
        Asserts.notBlank(agentId, "agentId");
        return dao.isAgentExist(agentId);
    }

    @Override
    public Collection<PrivateAgentInfo> find(final Tenant tenant) {
        Asserts.notNull(tenant, "tenant");

        final Set<String> regionNames = tenant.getRegionNames();
        if (CollectionUtils.isEmpty(regionNames)) {
            return Collections.emptyList();
        }
        return dao.find(tenant.getCloud(), tenant.getDisplayName(), regionNames);
    }

    @Override
    public Optional<PrivateAgentInfo> find(final Tenant tenant, final Region region) {
        Asserts.notNull(tenant, "tenant");
        Asserts.notNull(region, "region");

        return dao.find(tenant.getCloud(), tenant.getDisplayName(), region.getName());
    }
}
