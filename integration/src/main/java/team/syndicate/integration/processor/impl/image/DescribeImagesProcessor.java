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

package team.syndicate.integration.processor.impl.image;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.request.image.DescribeImageRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.image.Image;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractChatRequestProcessor;
import team.syndicate.management.service.IImageService;

import java.util.List;

@Service
@Description("this function can help user to list available images for new vms")
public class DescribeImagesProcessor extends AbstractChatRequestProcessor<DescribeImageRequest, DescribeImageRequest, List<Image>> {
    private final IImageService imageService;

    @Autowired
    public DescribeImagesProcessor(IImageService imageService) {
        super(DescribeImageRequest.class);
        this.imageService = imageService;
    }

    @Override
    protected List<Image> processRequest(DescribeImageRequest request, RequestContext requestContext) {
        return imageService.findByRegion(request.getRegion());
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_IMAGE;
    }
}
