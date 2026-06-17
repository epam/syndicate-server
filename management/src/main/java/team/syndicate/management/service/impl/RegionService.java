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
import team.syndicate.dao.repository.IRegionDao;
import team.syndicate.entity.db.region.Region;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IRegionService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

@Service
public class RegionService implements IRegionService {

    private final IRegionDao regionDao;

    @Autowired
    public RegionService(IRegionDao regionDao) {
        this.regionDao = regionDao;
    }

    @Override
    public Optional<Region> findByName(String regionName) {
        Asserts.notBlank(regionName, "regionName");
        return regionDao.findByName(regionName, false);
    }

    @Override
    public Region findByNameOrThrowException(String regionName) {
        return this.findByName(regionName)
                .orElseThrow(() -> ResourceNotFoundException.region(regionName));
    }

    @Override
    public Collection<Region> listByNames(final Set<String> regionNames) {
        Asserts.notEmpty(regionNames, "regionNames");
        return regionDao.listByNames(regionNames, false);
    }

    @Override
    public void save(final Region region) {
        Asserts.notNull(region, "region");
        regionDao.save(region);
    }
}
