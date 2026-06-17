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
import team.syndicate.dao.repository.IImageDao;
import team.syndicate.entity.db.image.Image;
import team.syndicate.management.service.IImageService;
import team.syndicate.utils.Asserts;

import java.util.List;
import java.util.Optional;

@Service
public class ImageService implements IImageService {

    private final IImageDao imageDao;

    @Autowired
    public ImageService(IImageDao imageDao) {
        this.imageDao = imageDao;
    }

    @Override
    public boolean isImageExist(String name, String regionId) {
        Asserts.notBlank(name, "name");
        Asserts.notBlank(regionId, "regionId");

        long imageCount = imageDao.countImages(name, regionId);
        return imageCount > 0;
    }

    @Override
    public List<Image> findByRegion(String regionId) {
        return imageDao.findByRegion(regionId);
    }

    @Override
    public void save(Image image) {
        Asserts.notNull(image, "image");
        imageDao.save(image);
    }

    @Override
    public Optional<Image> findByImageId(String regionId, String tenantName, String imageId) {
        Asserts.notBlank(regionId, "regionId");
        Asserts.notBlank(tenantName, "tenantName");
        Asserts.notBlank(imageId, "imageId");

        return imageDao.findByImageId(regionId, tenantName, imageId);
    }
}
