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

package team.syndicate.management.service;

import team.syndicate.entity.db.file.FileInfo;
import team.syndicate.entity.db.file.FileInfoType;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface IFileInfoService {
    boolean isFileExist(String tenantName, String fileName, FileInfoType fileInfoType, String owner);

    void save(FileInfo fileInfo);

    Collection<FileInfo> list(String tenantName, FileInfoType fileInfoType, String owner);

    Collection<FileInfo> list(String tenantName, Set<String> fileNames,
                              FileInfoType fileInfoType, String owner);

    Optional<FileInfo> find(String tenantName, String fileName, FileInfoType fileInfoType,
                            String owner);

    void delete(Set<String> fileInfoIds);
}
