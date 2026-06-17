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

package team.syndicate.reporting.storage.impl;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.entity.reporting.SystemSharedResource;
import team.syndicate.file.manager.IFileManager;
import team.syndicate.file.model.StorageObjectInfo;
import team.syndicate.reporting.exception.ResourceNotReadyException;
import team.syndicate.reporting.storage.IMailTemplateFileManager;
import team.syndicate.reporting.util.TemplatePathUtils;
import team.syndicate.utils.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class MailTemplateFileManager implements IMailTemplateFileManager {

    private static final String ID_TAG_KEY = "short_id";

    private final IFileManager fileManager;
    private final String bucketName;

    private final Cache<String/*short ID*/, String/*full key*/> shortIdWithKeyCache = CacheBuilder.newBuilder()
            .maximumSize(100)
            .expireAfterWrite(2, TimeUnit.HOURS)
            .build();

    @Autowired
    public MailTemplateFileManager(IFileManager fileManager,
                                   @Value("${reporting.template.bucket:reporting}") String bucketName) {
        this.fileManager = fileManager;
        this.bucketName = bucketName;
    }

    @Override
    public void save(final String owner, final String notificationId, final String content) {
        final String path = TemplatePathUtils.buildTemplatePath(owner, notificationId);
        fileManager.uploadFile(bucketName, path, content.getBytes());
    }

    @Override
    public byte[] getAsBytes(final String owner, final String notificationId) {
        final String path = TemplatePathUtils.buildTemplatePath(owner, notificationId);
        return fileManager.getFileContent(bucketName, path);
    }

    @Override
    public void delete(final String owner, final String notificationId) {
        final String path = TemplatePathUtils.buildTemplatePath(owner, notificationId);
        fileManager.deleteDirectory(bucketName, path);
    }

    @Override
    public Collection<SystemSharedResource> listSystemResources() {
        return fileManager.listObjects(bucketName, TemplatePathUtils.SYSTEM_SHARED_RESOURCES_PREFIX)
                .stream()
                .map(this::convert)
                .toList();
    }

    @Override
    public SystemSharedResource getSystemResource(final String shortId) {
        final String key = getObjectKey(shortId);
        return fileManager.listObjects(bucketName, key).stream()
                .findFirst()
                .map(this::convert)
                .orElse(null);
    }

    @Override
    public byte[] getSystemResourceContent(final String shortId) {
        final String key = getObjectKey(shortId);
        return fileManager.getFileContent(bucketName, key);
    }

    @Override
    public InputStream getFileStream(final String key) {
        return fileManager.getFileStream(bucketName, key);
    }

    @Override
    public long getLastModified(final InputStream fileStream) {
        return fileManager.getLastModified(fileStream);
    }

    @Override
    public Reader getFileReader(final InputStream fileStream,
                                final String encoding) throws UnsupportedEncodingException {
        return fileManager.getFileReader(fileStream, encoding);
    }

    @Override
    public void closeTemplateSource(final Object templateSource) throws IOException {
        fileManager.closeFileStream((InputStream) templateSource);
    }

    private String getObjectKey(String shortId) {
        final String key = shortIdWithKeyCache.getIfPresent(shortId);
        if (StringUtils.isBlank(key)) {
            throw new ResourceNotReadyException();
        }
        return key;
    }

    private SystemSharedResource convert(final StorageObjectInfo storageObjectInfo) {
        final String key = storageObjectInfo.getKey();
        Optional<String> shortId = shortIdWithKeyCache.asMap().entrySet()
                .stream()
                .filter(cacheEntry -> cacheEntry.getValue().equals(key))
                .map(Map.Entry::getKey)
                .findFirst();
        if (shortId.isEmpty()) {
            final Map<String, String> objectTags = fileManager.getObjectTags(bucketName, key);
            shortId = Optional.ofNullable(objectTags.get(ID_TAG_KEY));
            shortId.ifPresent(string -> shortIdWithKeyCache.put(string, key));
        }

        return new SystemSharedResource()
                .withKey(key)
                .withId(shortId.orElse("N/A"))
                .withUpdatedAt(storageObjectInfo.getModifiedAt());
    }
}
