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
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import team.syndicate.dao.mongodb.BaseDao;
import team.syndicate.dao.repository.IImageDao;
import team.syndicate.entity.db.image.Image;
import team.syndicate.entity.db.image.ImageType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ImageDao extends BaseDao<Image> implements IImageDao {

    @Autowired
    public ImageDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate, Image.class);
    }

    @Override
    public long countImages(String name, String regionId) {
        Criteria searchCriteria = Criteria.where(Image.Fields.NAME).is(name)
                .and(Image.Fields.REGION_ID).is(regionId);
        return super.count(Query.query(searchCriteria));
    }

    @Override
    public List<Image> findByRegion(String name) {
        Criteria searchCriteria = Criteria.where(Image.Fields.REGION).is(name);
        return new ArrayList<>(super.find(Query.query(searchCriteria)));
    }

    @Override
    public Optional<Image> findByImageId(String regionId, String tenantName, String imageId) {
        Criteria searchCriteria = Criteria.where(Image.Fields.REGION_ID).is(regionId)
                .and(Image.Fields.IMAGE_ID).is(imageId.toLowerCase())
                .orOperator(
                        Criteria.where(Image.Fields.IMAGE_TYPE).is(ImageType.PRIVATE)
                                .and(Image.Fields.TENANT_NAME).is(tenantName.toUpperCase()),
                        Criteria.where(Image.Fields.IMAGE_TYPE).ne(ImageType.PRIVATE)
                );
        return super.findOne(Query.query(searchCriteria));
    }
}
