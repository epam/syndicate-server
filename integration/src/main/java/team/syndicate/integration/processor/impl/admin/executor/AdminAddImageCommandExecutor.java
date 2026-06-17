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

package team.syndicate.integration.processor.impl.admin.executor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.image.Image;
import team.syndicate.entity.db.image.ImageType;
import team.syndicate.entity.db.image.OsType;
import team.syndicate.entity.db.region.Region;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.admin.AdminCommandResponse;
import team.syndicate.integration.processor.impl.admin.action.AdminActionType;
import team.syndicate.integration.processor.impl.admin.command.AdminAddImageCommand;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IImageService;
import team.syndicate.management.service.IRegionService;
import team.syndicate.utils.StringUtils;

import java.net.HttpURLConnection;

@Component
public class AdminAddImageCommandExecutor extends AbstractAdminCommandExecutor<AdminAddImageCommand, Void> {

    private final IRegionService regionService;
    private final IImageService imageService;

    @Autowired
    public AdminAddImageCommandExecutor(IRegionService regionService, IImageService imageService) {
        super(AdminAddImageCommand.class);
        this.regionService = regionService;
        this.imageService = imageService;
    }

    @Override
    public AdminActionType getType() {
        return AdminActionType.OPENSTACK_ADD_PUBLIC_IMAGE_COMMAND;
    }

    @Override
    public void validate(AdminAddImageCommand command) {
        BadRequestException.checkNotBlank(command.getImageId(), "image ID");
        BadRequestException.checkNotBlank(command.getDescription(), "description");
        BadRequestException.checkNotNull(command.getOsType(), "OS type");
        BadRequestException.checkOneSpecified(command.getRegion(), command.isAllRegions(), "Only one parameter is allowed: region or all regions");
    }

    @Override
    public AdminCommandResponse<Void> doExecute(AdminAddImageCommand command, RequestContext requestContext) {
        String regionName = command.getRegion();
        String imageId = command.getImageId();
        String description = command.getDescription();
        OsType osType = command.getOsType();

        if (StringUtils.isNotBlank(regionName)) {
            Region region = regionService.findByName(regionName)
                    .orElseThrow(() -> ResourceNotFoundException.region(regionName));
            return processSingleRegion(region, imageId, description, osType);
        }
        return AdminCommandResponse.error("All regions option is not supported yet");
    }

    private AdminCommandResponse<Void> processSingleRegion(Region region, String imageId, String description, OsType osType) {
        boolean imageExist = imageService.isImageExist(imageId, region.getRegionId());
        if (imageExist) {
            return AdminCommandResponse.error(HttpURLConnection.HTTP_CONFLICT,
                    String.format("Image '%s' already exists in region %s", imageId, region.getName()));
        }

        Image newImage = new Image()
                .withName(imageId)
                .withImageId(imageId.toLowerCase())
                .withDescription(description)
                .withRegion(region.getName())
                .withRegionId(region.getRegionId())
                .withOsType(osType)
                .withImageType(ImageType.fromOsType(osType));
        imageService.save(newImage);
        return AdminCommandResponse.success("Image was successfully added");
    }
}
