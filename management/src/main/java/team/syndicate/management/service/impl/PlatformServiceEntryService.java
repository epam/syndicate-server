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
import team.syndicate.dao.repository.IPlatformServiceEntryDao;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.entity.db.paas.PlatformServiceEntryState;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.model.paas.PlatformServiceTask;
import team.syndicate.management.service.IPlatformServiceEntryService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class PlatformServiceEntryService implements IPlatformServiceEntryService {

    private final IPlatformServiceEntryDao serviceEntryDao;

    @Autowired
    public PlatformServiceEntryService(IPlatformServiceEntryDao serviceEntryDao) {
        this.serviceEntryDao = serviceEntryDao;
    }

    @Override
    public void save(final PlatformServiceEntry platformServiceEntry) {
        Asserts.notNull(platformServiceEntry, "platformServiceEntry");
        serviceEntryDao.save(platformServiceEntry);
    }

    @Override
    public Optional<PlatformServiceEntry> findById(final String serviceEntryId) {
        Asserts.notBlank(serviceEntryId, "serviceEntryId");
        return serviceEntryDao.findById(serviceEntryId);
    }

    @Override
    public Collection<PlatformServiceEntry> find(final Region region, final Tenant tenant, final String serviceName, final String owner) {
        Asserts.notNull(region, "region");
        Asserts.notNull(tenant, "tenant");
        return serviceEntryDao.find(region.getName(), tenant.getName(), serviceName, owner);
    }

    @Override
    public Optional<PlatformServiceEntry> findById(final Region region, final Tenant tenant, final String serviceEntryId) {
        Asserts.notNull(region, "region");
        Asserts.notNull(tenant, "tenant");
        Asserts.notBlank(serviceEntryId, "serviceEntryId");
        return serviceEntryDao.findById(region.getName(), tenant.getName(), tenant.getCloud(), serviceEntryId);
    }

    @Override
    public void delete(final PlatformServiceEntry serviceEntry) {
        Asserts.notNull(serviceEntry, "serviceEntry");
        serviceEntryDao.delete(serviceEntry);
    }

    @Override
    public boolean isServiceActivationExist(final String serviceName) {
        Asserts.notBlank(serviceName, "serviceName");
        final long activationsCount = serviceEntryDao.count(serviceName);
        return activationsCount > 0;
    }

    @Override
    public void updateServiceEntryState(final PlatformServiceEntry entry, final PlatformServiceEntryState newState) {
        Asserts.notNull(entry, "entry");
        Asserts.notNull(newState, "newState");

        if (entry.getState() == newState) {
            return;
        }

        serviceEntryDao.updateServiceEntrySet(entry.getServiceEntryId(), Collections.singletonMap(PlatformServiceEntry.Fields.STATE, newState));
        entry.withState(newState);
    }

    @Override
    public String addTaskInProgress(final PlatformServiceEntry entry, final PlatformServiceTask task) {
        Asserts.notNull(entry, "entry");
        Asserts.notNull(task, "task");

        final Map<String, String> providerParams = entry.getDeploymentInfo().getProviderParams();
        final String taskId = UUID.randomUUID().toString();
        providerParams.put(PlatformServiceDeploymentInfo.Fields.TASK_ID, taskId);
        providerParams.put(PlatformServiceDeploymentInfo.Fields.TASK_NAME, task.name());

        serviceEntryDao.updateServiceEntrySet(entry.getServiceEntryId(), Map.of(
                getTaskIdField(), taskId,
                getTaskNameField(), task.name()
        ));

        return taskId;
    }

    @Override
    public void removeTask(final PlatformServiceEntry entry) {
        Asserts.notNull(entry, "entry");

        final Map<String, String> providerParams = entry.getDeploymentInfo().getProviderParams();
        providerParams.remove(PlatformServiceDeploymentInfo.Fields.TASK_ID);
        providerParams.remove(PlatformServiceDeploymentInfo.Fields.TASK_NAME);

        serviceEntryDao.updateServiceEntryUnset(entry.getServiceEntryId(), Set.of(getTaskIdField(), getTaskNameField()));
    }

    @Override
    public Optional<PlatformServiceEntry> findByAgentServiceEntryId(final String agentServiceEntryId) {
        Asserts.notBlank(agentServiceEntryId, "agentServiceEntryId");
        return serviceEntryDao.findByAgentServiceEntryId(agentServiceEntryId);
    }

    private String getTaskIdField() {
        return serviceEntryDao.concatenateNestedField(PlatformServiceEntry.Fields.DEPLOYMENT_INFO,
                PlatformServiceDeploymentInfo.Fields.PROVIDER_PARAMS, PlatformServiceDeploymentInfo.Fields.TASK_ID);
    }

    private String getTaskNameField() {
        return serviceEntryDao.concatenateNestedField(PlatformServiceEntry.Fields.DEPLOYMENT_INFO,
                PlatformServiceDeploymentInfo.Fields.PROVIDER_PARAMS, PlatformServiceDeploymentInfo.Fields.TASK_NAME);
    }
}
