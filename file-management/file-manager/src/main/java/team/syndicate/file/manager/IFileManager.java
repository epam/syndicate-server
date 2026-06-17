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

package team.syndicate.file.manager;

import team.syndicate.file.model.StorageObjectInfo;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.util.Collection;
import java.util.Map;

public interface IFileManager {
    void uploadFile(String bucketName, String key, byte[] fileContent);

    void uploadFile(String bucketName, String key, String fileContent);

    void uploadDirectory(String bucketName, String key, File directory);

    void downloadDirectory(String bucketName, String key, File targetDirectory);

    byte[] getFileContent(String bucketName, String key);

    void copyFile(String sourceBucket, String sourceKey, String destinationBucket, String destinationKey);

    void copyDirectoryContent(String sourceBucket, String sourceKey,
                              String destinationBucket, String destinationKey);

    void deleteDirectory(String bucketName, String key);

    Collection<StorageObjectInfo> listObjects(String bucketName, String prefix);

    Map<String, String> getObjectTags(String bucketName, String key);

    InputStream getFileStream(String bucketName, String key);

    long getLastModified(InputStream fileStream);

    Reader getFileReader(InputStream fileStream, String encoding) throws UnsupportedEncodingException;

    default void closeFileStream(InputStream fileStream) throws IOException {
        fileStream.close();
    }
}
