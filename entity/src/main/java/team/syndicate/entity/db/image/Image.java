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

package team.syndicate.entity.db.image;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.UUID;

@Document(collection = "Images")
public class Image implements DbEntity {

    @Id
    private String id;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.IMAGE_ID)
    @JsonProperty(Fields.IMAGE_ID)
    private String imageId;
    @Field(Fields.DESCRIPTION)
    @JsonProperty(Fields.DESCRIPTION)
    private String description;
    @Field(Fields.OS_TYPE)
    @JsonProperty(Fields.OS_TYPE)
    private OsType osType;
    @Field(Fields.REGION)
    @JsonProperty(Fields.REGION)
    private String region;
    @Field(Fields.REGION_ID)
    @JsonProperty(Fields.REGION_ID)
    private String regionId;
    @Field(Fields.TENANT_NAME)
    @JsonProperty(Fields.TENANT_NAME)
    private String tenantName;
    @Field(Fields.IMAGE_TYPE)
    @JsonProperty(Fields.IMAGE_TYPE)
    private ImageType imageType;

    public Image() {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Image withName(String name) {
        this.name = name;
        return this;
    }

    public String getImageId() {
        return imageId;
    }

    public Image withImageId(String imageId) {
        this.imageId = imageId;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Image withDescription(String description) {
        this.description = description;
        return this;
    }

    public OsType getOsType() {
        return osType;
    }

    public Image withOsType(OsType osType) {
        this.osType = osType;
        return this;
    }

    public String getRegion() {
        return region;
    }

    public Image withRegion(String region) {
        this.region = region;
        return this;
    }

    public String getRegionId() {
        return regionId;
    }

    public Image withRegionId(String regionId) {
        this.regionId = regionId;
        return this;
    }

    public ImageType getImageType() {
        return imageType;
    }

    public Image withImageType(ImageType imageType) {
        this.imageType = imageType;
        return this;
    }

    public static final class Fields {
        public static final String ID = "id";
        public static final String NAME = "name";
        public static final String IMAGE_ID = "imageId";
        public static final String DESCRIPTION = "description";
        public static final String OS_TYPE = "osType";
        public static final String REGION = "region";
        public static final String REGION_ID = "regionId";
        public static final String TENANT_NAME = "tenantName";
        public static final String IMAGE_TYPE = "imageType";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
