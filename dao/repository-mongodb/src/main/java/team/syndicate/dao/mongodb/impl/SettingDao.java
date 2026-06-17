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

import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.ISettingDao;
import team.syndicate.entity.db.setting.Setting;
import team.syndicate.utils.JsonUtils;

import java.util.Optional;

@Component
public class SettingDao extends BaseDao<Setting> implements ISettingDao {

    @Autowired
    public SettingDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, Setting.class);
    }

    @Override
    public <T> Optional<Setting<T>> findByName(final String settingName) {
        CriteriaDefinition searchCriteria = Criteria.where(Setting.Fields.NAME).is(settingName);
        Optional<Setting> one = super.findOne(Query.query(searchCriteria));
        return one.map(doc -> JsonUtils.convertValue(doc, new TypeReference<>() {}));
    }

    @Override
    public void saveSetting(Setting obj) {
        CriteriaDefinition searchCriteria = Criteria.where(Setting.Fields.NAME).is(obj.getName());
        Query query = Query.query(searchCriteria);
        Optional<Setting> existingOp = super.findOne(query);
        if (existingOp.isEmpty()) {
            super.save(obj);
        } else {
            Setting existing = existingOp.get();
            super.remove(query);
            super.save(new Setting(existing.getName(), obj.getValue()));
        }
    }
}
