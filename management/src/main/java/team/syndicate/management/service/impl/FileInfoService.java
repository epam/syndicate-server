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
import team.syndicate.dao.repository.IFileInfoDao;
import team.syndicate.entity.db.file.FileInfo;
import team.syndicate.entity.db.file.FileInfoType;
import team.syndicate.management.service.IFileInfoService;
import team.syndicate.utils.Asserts;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

@Service
public class FileInfoService implements IFileInfoService {

    private final IFileInfoDao fileInfoDao;

    @Autowired
    public FileInfoService(IFileInfoDao fileInfoDao) {
        this.fileInfoDao = fileInfoDao;
    }

    @Override
    public boolean isFileExist(final String tenantName, final String fileName, final FileInfoType fileInfoType, final String owner) {
        validateParams(tenantName, fileName, fileInfoType, owner);
        return fileInfoDao.isFileExist(tenantName, fileName, fileInfoType, owner);
    }

    @Override
    public void save(final FileInfo fileInfo) {
        Asserts.notNull(fileInfo, "fileInfo");
        fileInfoDao.save(fileInfo);
    }

    @Override
    public Collection<FileInfo> list(final String tenantName, final FileInfoType fileInfoType, final String owner) {
        validateParams(tenantName, fileInfoType, owner);
        return fileInfoDao.list(tenantName, fileInfoType, owner);
    }

    @Override
    public Collection<FileInfo> list(final String tenantName, final Set<String> fileNames,
                                     final FileInfoType fileInfoType, final String owner) {
        validateParams(tenantName, fileInfoType, owner);
        Asserts.notEmpty(fileNames, "fileNames");

        return fileInfoDao.list(tenantName, fileNames, fileInfoType, owner);
    }

    @Override
    public Optional<FileInfo> find(final String tenantName, final String fileName, final FileInfoType fileInfoType,
                                   final String owner) {
        validateParams(tenantName, fileName, fileInfoType, owner);
        return fileInfoDao.find(tenantName, fileName, fileInfoType, owner);
    }

    @Override
    public void delete(final Set<String> fileInfoIds) {
        Asserts.notEmpty(fileInfoIds, "fileInfoIds");
        fileInfoDao.delete(fileInfoIds);
    }

    private void validateParams(final String tenantName, final String fileName, final FileInfoType fileInfoType,
                                final String owner) {
        validateParams(tenantName, fileInfoType, owner);
        Asserts.notBlank(fileName, "fileName");
    }

    private void validateParams(final String tenantName, final FileInfoType fileInfoType, final String owner) {
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notNull(fileInfoType, "fileInfoType");
        Asserts.notBlank(owner, "owner");
    }
}
