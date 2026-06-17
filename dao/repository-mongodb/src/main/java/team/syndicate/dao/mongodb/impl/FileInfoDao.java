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
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IFileInfoDao;
import team.syndicate.entity.db.file.FileInfo;
import team.syndicate.entity.db.file.FileInfoType;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

@Component
public class FileInfoDao extends BaseDao<FileInfo> implements IFileInfoDao {

    @Autowired
    public FileInfoDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, FileInfo.class);
    }

    @Override
    public boolean isFileExist(final String tenantName, final String fileName, final FileInfoType fileInfoType, final String owner) {
        final CriteriaDefinition searchCriteria = buildCommonCriteria(tenantName, fileName, fileInfoType, owner);
        return super.exists(Query.query(searchCriteria));
    }

    @Override
    public Collection<FileInfo> list(final String tenantName, final FileInfoType fileInfoType, final String owner) {
        final CriteriaDefinition searchCriteria = buildCommonCriteria(tenantName, fileInfoType, owner);
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public Collection<FileInfo> list(final String tenantName, final Set<String> fileNames,
                                     final FileInfoType fileInfoType, final String owner) {
        final CriteriaDefinition searchCriteria = buildCommonCriteria(tenantName, fileInfoType, owner)
                .and(FileInfo.Fields.NAME).in(fileNames);
        return super.find(Query.query(searchCriteria));
    }

    @Override
    public Optional<FileInfo> find(final String tenantName, final String fileName, final FileInfoType fileInfoType,
                                   final String owner) {
        final CriteriaDefinition searchCriteria = buildCommonCriteria(tenantName, fileName, fileInfoType, owner);
        return super.findOne(Query.query(searchCriteria));
    }

    @Override
    public void delete(final Set<String> fileInfoIds) {
        final CriteriaDefinition searchCriteria = Criteria.where(FileInfo.Fields.FILE_ID).in(fileInfoIds);
        super.remove(Query.query(searchCriteria));
    }

    private Criteria buildCommonCriteria(final String tenantName, final String fileName, final FileInfoType fileInfoType,
                                         final String owner) {
        return buildCommonCriteria(tenantName, fileInfoType, owner)
                .and(FileInfo.Fields.NAME).is(fileName);
    }

    private Criteria buildCommonCriteria(final String tenantName, final FileInfoType fileInfoType, final String owner) {
        return Criteria.where(FileInfo.Fields.TENANT_NAME).is(tenantName)
                .and(FileInfo.Fields.TYPE).is(fileInfoType)
                .and(FileInfo.Fields.OWNER).is(owner);
    }
}
