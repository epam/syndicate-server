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
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationExpression;
import org.springframework.data.mongodb.core.aggregation.BooleanOperators;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ISshKeyDao;
import team.syndicate.entity.db.ssh_key.SshKey;
import team.syndicate.entity.db.ssh_key.SshKeySpread;
import team.syndicate.entity.ssh_key.params.DescribeSshKeysParams;
import team.syndicate.utils.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.ArrayOperators.Filter.filter;
import static org.springframework.data.mongodb.core.aggregation.ComparisonOperators.Eq.valueOf;

@Component
public class SshKeyDao extends BaseDao<SshKey> implements ISshKeyDao {

    @Autowired
    public SshKeyDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, SshKey.class);
    }

    @Override
    public Optional<SshKey> findByOwnerAndName(String owner, String name) {
        Criteria searchCriteria = Criteria.where(SshKey.Fields.OWNER).is(owner).and(SshKey.Fields.NAME).is(name);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public boolean isKeyExist(final String name) {
        final Criteria searchCriteria = Criteria.where(SshKey.Fields.NAME).is(name);
        return super.exists(Query.query(searchCriteria));
    }

    @Override
    public Optional<SshKey> findByPublicPart(final String publicPart) {
        final Criteria searchCriteria = Criteria.where(SshKey.Fields.PUBLIC_PART).is(publicPart);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public Collection<SshKey> list(final DescribeSshKeysParams params) {
        final String owner = params.getOwner();
        final String keyName = params.getKeyName();
        final String cloud = params.getCloud();
        final String tenantDisplayName = params.getTenantDisplayName();
        final String regionName = params.getRegionName();

        final Criteria searchCriteria = Criteria.where(SshKey.Fields.OWNER).is(owner);
        if (StringUtils.isNotBlank(keyName)) {
            searchCriteria.and(SshKey.Fields.NAME).is(keyName);
        }
        if (StringUtils.areBlank(cloud, tenantDisplayName, regionName)) {
            return super.find(Query.query(searchCriteria));
        }

        final MatchOperation matchSearchCriteria = Aggregation.match(searchCriteria);
        final AggregationExpression condition = buildCondition(cloud, tenantDisplayName, regionName);
        final ProjectionOperation projection = project().andInclude(SshKey.Fields.OWNER, SshKey.Fields.NAME)
                .and(filter(SshKey.Fields.SPREADS)
                        .as("spread")
                        .by(condition))
                .as(SshKey.Fields.SPREADS);
        final MatchOperation filterOutEmptySpreads = Aggregation.match(Criteria.where(SshKey.Fields.SPREADS).gt(Collections.emptyList()));
        final Aggregation aggregation = Aggregation.newAggregation(matchSearchCriteria, projection, filterOutEmptySpreads);
        return super.aggregate(aggregation);
    }

    private AggregationExpression buildCondition(final String cloud, final String tenantDisplayName, final String regionName) {
        BooleanOperators.And and = addCondition(SshKeySpread.Fields.CLOUD, cloud, null);
        and = addCondition(SshKeySpread.Fields.TENANT_DISPLAY_NAME, tenantDisplayName, and);
        return addCondition(SshKeySpread.Fields.REGION_NAME, regionName, and);
    }

    private BooleanOperators.And addCondition(final String nestedField, final String value, final BooleanOperators.And andOperator) {
        if (StringUtils.isBlank(value)) {
            return andOperator;
        }

        final String field = concatenateNestedField("spread", nestedField);
        final ComparisonOperators.Eq equalsOperator = valueOf(field).equalToValue(value);
        if (andOperator == null) {
            return BooleanOperators.And.and(equalsOperator);
        } else {
            return andOperator.andExpression(equalsOperator);
        }
    }
}
