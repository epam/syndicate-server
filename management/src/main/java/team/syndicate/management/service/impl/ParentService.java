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
import team.syndicate.dao.repository.IParentDao;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.entity.db.parent.ParentType;
import team.syndicate.management.service.IParentService;
import team.syndicate.utils.Asserts;

import java.util.Optional;

@Service
public class ParentService implements IParentService {

    private final IParentDao parentDao;

    @Autowired
    public ParentService(IParentDao parentDao) {
        this.parentDao = parentDao;
    }

    @Override
    public void save(final Parent parent) {
        Asserts.notNull(parent, "parent");
        parentDao.save(parent);
    }

    @Override
    public boolean isParentExist(final ParentType parentType) {
        Asserts.notNull(parentType, "parentType");
        return parentDao.isParentExist(parentType);
    }

    @Override
    public Optional<Parent> find(final String parentId) {
        Asserts.notBlank(parentId, "parentId");
        final Optional<Parent> parent = parentDao.find(parentId);
        if (parent.isEmpty()) {
            return Optional.empty();
        }
        final String type = parent.get().getType();
        final ParentType parentType = ParentType.fromString(type);
        if (parentType == null) {
            return Optional.empty();
        }
        return parent;
    }

    @Override
    public Optional<Parent> find(final ParentType parentType) {
        Asserts.notNull(parentType, "parentType");
        Asserts.isFalse(parentType.isAllowMultiple(), "parentType must be single-instance");
        return parentDao.find(parentType);
    }
}
