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
import team.syndicate.dao.repository.IApplicationDao;
import team.syndicate.entity.db.application.Application;
import team.syndicate.management.service.IApplicationService;
import team.syndicate.utils.Asserts;

import java.util.Optional;

@Service
public class ApplicationService implements IApplicationService {

    private final IApplicationDao applicationDao;

    @Autowired
    public ApplicationService(IApplicationDao applicationDao) {
        this.applicationDao = applicationDao;
    }

    @Override
    public void save(final Application application) {
        Asserts.notNull(application, "application");
        applicationDao.save(application);
    }

    @Override
    public Optional<Application> find(final String applicationId) {
        Asserts.notBlank(applicationId, "applicationId");
        return applicationDao.find(applicationId);
    }
}
