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

package team.syndicate.dao.mongodb.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IRegionDao;
import team.syndicate.entity.db.region.Region;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

@Component
public class RegionDao extends BaseDao<Region> implements IRegionDao {

    @Autowired
    public RegionDao(@Qualifier("cdmMongoTemplate") MongoTemplate mongoTemplate) {
        super(mongoTemplate, Region.class);
    }

    @Override
    public Optional<Region> findById(String regionId) {
        CriteriaDefinition searchCriteria = Criteria.where(Region.Fields.REGION_ID).is(regionId)
                .and(Region.Fields.ACTIVE).is(true);

        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Optional<Region> findByName(String regionName, boolean includeInactive) {
        Criteria searchCriteria = Criteria.where(Region.Fields.NAME).is(regionName.toUpperCase());
        if (!includeInactive) {
            searchCriteria.and(Region.Fields.ACTIVE).is(true);
        }

        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Collection<Region> listByNames(final Set<String> regionNames, final boolean includeInactive) {
        Criteria searchCriteria = Criteria.where(Region.Fields.NAME).in(regionNames.stream().map(String::toUpperCase).toList());
        if (!includeInactive) {
            searchCriteria.and(Region.Fields.ACTIVE).is(true);
        }

        return super.find(Query.query(searchCriteria));
    }
}
