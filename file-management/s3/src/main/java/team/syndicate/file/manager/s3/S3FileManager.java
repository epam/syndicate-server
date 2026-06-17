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

package team.syndicate.file.manager.s3;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.GetObjectTaggingRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.model.Tag;
import software.amazon.awssdk.transfer.s3.S3TransferManager;
import software.amazon.awssdk.transfer.s3.model.DirectoryDownload;
import software.amazon.awssdk.transfer.s3.model.DirectoryUpload;
import software.amazon.awssdk.transfer.s3.model.DownloadDirectoryRequest;
import software.amazon.awssdk.transfer.s3.model.UploadDirectoryRequest;
import team.syndicate.file.manager.IFileManager;
import team.syndicate.file.model.StorageObjectInfo;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class S3FileManager implements IFileManager {

    private final S3Client s3Client;
    private final S3TransferManager transferManager;

    @Autowired
    public S3FileManager(S3Client s3Client,
                         S3TransferManager transferManager) {
        this.s3Client = s3Client;
        this.transferManager = transferManager;
    }

    @Override
    public void uploadFile(final String bucketName, final String key, final byte[] fileContent) {
        final PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(fileContent));
    }

    @Override
    public void uploadFile(final String bucketName, final String key, final String fileContent) {
        this.uploadFile(bucketName, key, fileContent.getBytes());
    }

    @Override
    public void uploadDirectory(final String bucketName, final String key, final File directory) {
        UploadDirectoryRequest request = UploadDirectoryRequest.builder()
                .source(Path.of(directory.getAbsolutePath()))
                .bucket(bucketName)
                .s3Prefix(key)
                .build();
        DirectoryUpload directoryUpload = transferManager.uploadDirectory(request);
        directoryUpload.completionFuture().join();
    }

    @Override
    public void downloadDirectory(final String bucketName, final String key, final File targetDirectory) {
        DownloadDirectoryRequest request = DownloadDirectoryRequest.builder()
                .bucket(bucketName)
                .destination(targetDirectory.toPath())
                .listObjectsV2RequestTransformer(transformer -> transformer.prefix(key))
                .build();
        DirectoryDownload directoryDownload = transferManager.downloadDirectory(request);
        directoryDownload.completionFuture().join();
    }

    @Override
    public byte[] getFileContent(final String bucketName, final String key) {
        final GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        final ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(getObjectRequest);
        return objectBytes.asByteArray();
    }

    @Override
    public void copyFile(final String sourceBucket, final String sourceKey,
                         final String destinationBucket, final String destinationKey) {
        final CopyObjectRequest copyRequest = CopyObjectRequest.builder()
                .sourceBucket(sourceBucket)
                .sourceKey(sourceKey)
                .destinationBucket(destinationBucket)
                .destinationKey(destinationKey)
                .build();
        s3Client.copyObject(copyRequest);
    }

    @Override
    public void copyDirectoryContent(final String sourceBucket, final String sourceKey,
                                     final String destinationBucket, final String destinationKey) {
        final ListObjectsRequest listObjectsRequest = ListObjectsRequest.builder()
                .bucket(sourceBucket)
                .prefix(sourceKey)
                .build();
        final ListObjectsResponse listObjectsResponse = s3Client.listObjects(listObjectsRequest);
        final List<S3Object> contents = listObjectsResponse.contents();
        if (contents.isEmpty()) {
            return;
        }

        for (S3Object object : contents) {
            final CopyObjectRequest copyRequest = CopyObjectRequest.builder()
                    .sourceBucket(sourceBucket)
                    .sourceKey(object.key())
                    .destinationBucket(destinationBucket)
                    .destinationKey(destinationKey + object.key().substring(object.key().lastIndexOf("/")))
                    .build();
            s3Client.copyObject(copyRequest);
        }
    }

    @Override
    public void deleteDirectory(final String bucketName, final String key) {
        final ListObjectsRequest listObjectsRequest = ListObjectsRequest.builder()
                .bucket(bucketName)
                .prefix(key)
                .build();
        final ListObjectsResponse listObjectsResponse = s3Client.listObjects(listObjectsRequest);
        final List<S3Object> contents = listObjectsResponse.contents();
        if (contents.isEmpty()) {
            return;
        }

        final Collection<ObjectIdentifier> objectsToDelete = contents.stream()
                .map(S3Object::key)
                .map(keyToDelete -> ObjectIdentifier.builder().key(keyToDelete).build())
                .toList();
        final DeleteObjectsRequest deleteObjectsRequest = DeleteObjectsRequest.builder()
                .bucket(bucketName)
                .delete(builder -> builder.objects(objectsToDelete).build())
                .build();
        s3Client.deleteObjects(deleteObjectsRequest);
    }

    @Override
    public Collection<StorageObjectInfo> listObjects(final String bucketName, final String prefix) {
        final ListObjectsV2Request.Builder requestBuilder = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix(prefix);
        final Collection<StorageObjectInfo> objects = new ArrayList<>();
        String continuationToken = null;
        do {
            final ListObjectsV2Request request = requestBuilder.continuationToken(continuationToken).build();
            final ListObjectsV2Response listObjectsResponse = s3Client.listObjectsV2(request);
            final List<StorageObjectInfo> storageObjects = listObjectsResponse.contents().stream()
                    .map(s3Object -> new StorageObjectInfo()
                            .withKey(s3Object.key())
                            .withModifiedAt(Date.from(s3Object.lastModified())))
                    .toList();
            objects.addAll(storageObjects);
            continuationToken = listObjectsResponse.continuationToken();
        } while (continuationToken != null);
        return objects;
    }

    @Override
    public Map<String, String> getObjectTags(final String bucketName, final String key) {
        final GetObjectTaggingRequest request = GetObjectTaggingRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        return s3Client.getObjectTagging(request).tagSet()
                .stream()
                .collect(Collectors.toMap(Tag::key, Tag::value));
    }

    @Override
    public InputStream getFileStream(final String bucketName, final String key) {
        return s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build()
        );
    }

    @Override
    public long getLastModified(final InputStream fileStream) {
        ResponseInputStream<GetObjectResponse> responseStream = (ResponseInputStream<GetObjectResponse>) fileStream;
        return responseStream.response().lastModified().toEpochMilli();
    }

    @Override
    public Reader getFileReader(final InputStream fileStream, final String encoding) throws UnsupportedEncodingException {
        return new BufferedReader(new InputStreamReader(fileStream, encoding));
    }
}
