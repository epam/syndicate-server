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
import team.syndicate.dao.repository.IPlatformServiceDefinitionDao;
import team.syndicate.entity.db.paas.PlatformServiceDefinition;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.service.IPlatformServiceDefinitionService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Optional;

@Service
public class PlatformServiceDefinitionService implements IPlatformServiceDefinitionService {

    private final IPlatformServiceDefinitionDao serviceDefinitionDao;

    @Autowired
    public PlatformServiceDefinitionService(IPlatformServiceDefinitionDao serviceDefinitionDao) {
        this.serviceDefinitionDao = serviceDefinitionDao;
    }

    @Override
    public boolean isServiceExist(final String serviceName) {
        Asserts.notBlank(serviceName, "serviceName");
        return serviceDefinitionDao.isServiceDefinitionExist(serviceName);
    }

    @Override
    public void save(final PlatformServiceDefinition serviceDefinition) {
        Asserts.notNull(serviceDefinition, "serviceDefinition");
        serviceDefinitionDao.save(serviceDefinition);
    }

    @Override
    public Optional<PlatformServiceDefinition> findByName(final String serviceName) {
        Asserts.notBlank(serviceName, "serviceName");
        return serviceDefinitionDao.findByName(serviceName);
    }

    @Override
    public Collection<PlatformServiceDefinition> findByTenant(final Tenant tenant,
                                                              final PlatformServiceDeploymentType deploymentType) {
        Asserts.notNull(tenant, "tenant");
        return serviceDefinitionDao.findByTenant(tenant.getDisplayName(), tenant.getCloud(), deploymentType);
    }

    @Override
    public Optional<PlatformServiceDefinition> findByNameAndTenant(final String serviceName, final Tenant tenant) {
        Asserts.notBlank(serviceName, "serviceName");
        Asserts.notNull(tenant, "tenant");
        return serviceDefinitionDao.findByNameAndTenant(serviceName, tenant.getDisplayName(), tenant.getCloud());
    }

    @Override
    public Optional<PlatformServiceDefinition> findByServiceName(final String serviceName,
                                                                 final PlatformServiceDeploymentType deploymentType) {
        Asserts.notBlank(serviceName, "serviceName");
        return serviceDefinitionDao.find(serviceName, deploymentType);
    }

    @Override
    public Optional<PlatformServiceDefinition> findByNameAndPrivateAgentId(final String serviceName, final String privateAgentId) {
        Asserts.notBlank(serviceName, "serviceName");
        Asserts.notBlank(privateAgentId, "privateAgentId");
        return serviceDefinitionDao.findByNameAndPrivateAgentId(serviceName, privateAgentId);
    }

    @Override
    public void delete(final PlatformServiceDefinition serviceDefinition) {
        Asserts.notNull(serviceDefinition, "serviceDefinition");
        serviceDefinitionDao.delete(serviceDefinition);
    }
}
