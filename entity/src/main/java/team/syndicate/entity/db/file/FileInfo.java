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

package team.syndicate.entity.db.file;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.UUID;

@Document(collection = "FileInfos")
public class FileInfo implements DbEntity {

    @Id
    private String fileId;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.CLOUD)
    @JsonProperty(Fields.CLOUD)
    private String cloud;
    @Field(Fields.TENANT_NAME)
    @JsonProperty(Fields.TENANT_NAME)
    private String tenantName;
    @Field(Fields.TENANT_DISPLAY_NAME)
    @JsonProperty(Fields.TENANT_DISPLAY_NAME)
    private String tenantDisplayName;
    @Field(Fields.TYPE)
    @JsonProperty(Fields.TYPE)
    private FileInfoType type;
    @Field(Fields.SIZE)
    @JsonProperty(Fields.SIZE)
    private long size;
    @Field(Fields.OWNER)
    @JsonProperty(Fields.OWNER)
    private String owner;
    @Field(Fields.STORAGE_DATA)
    @JsonProperty(Fields.STORAGE_DATA)
    private FileInfoStorageData storageData;

    public FileInfo() {
        this.fileId = UUID.randomUUID().toString();
    }

    public String getFileId() {
        return fileId;
    }

    public String getName() {
        return name;
    }

    public FileInfo withName(String name) {
        this.name = name;
        return this;
    }

    public String getCloud() {
        return cloud;
    }

    public FileInfo withCloud(String cloud) {
        this.cloud = cloud;
        return this;
    }

    public String getTenantName() {
        return tenantName;
    }

    public FileInfo withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getTenantDisplayName() {
        return tenantDisplayName;
    }

    public FileInfo withTenantDisplayName(String tenantDisplayName) {
        this.tenantDisplayName = tenantDisplayName;
        return this;
    }

    public FileInfoType getType() {
        return type;
    }

    public FileInfo withType(FileInfoType type) {
        this.type = type;
        return this;
    }

    public long getSize() {
        return size;
    }

    public FileInfo withSize(long size) {
        this.size = size;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public FileInfo withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public FileInfoStorageData getStorageData() {
        return storageData;
    }

    public FileInfo withStorageData(FileInfoStorageData storageData) {
        this.storageData = storageData;
        return this;
    }

    public static final class Fields {

        public static final String FILE_ID = "fileId";
        public static final String NAME = "name";
        public static final String CLOUD = "cloud";
        public static final String TENANT_NAME = "tenantName";
        public static final String TENANT_DISPLAY_NAME = "tenantDisplayName";
        public static final String TYPE = "type";
        public static final String SIZE = "size";
        public static final String OWNER = "owner";
        public static final String STORAGE_DATA = "storageData";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
