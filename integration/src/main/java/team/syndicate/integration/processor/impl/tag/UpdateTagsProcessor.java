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

package team.syndicate.integration.processor.impl.tag;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.instance.SdkResourceTagDto;
import io.maestro3.sdk.v3.request.tag.UpdateTagsRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.tag.TagActionResult;
import team.syndicate.entity.tag.params.UpdateInstanceTagsParams;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.tag.ITagsManagementService;

import java.util.Collection;

@Component
public class UpdateTagsProcessor extends AbstractInstanceTagProcessor<UpdateTagsRequest, Collection<TagActionResult>> {

    @Autowired
    public UpdateTagsProcessor(ITagsManagementService tagsManagementService) {
        super(UpdateTagsRequest.class, tagsManagementService);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.UPDATE_TAGS;
    }

    @Override
    protected void validateRequest(final UpdateTagsRequest request) {
        super.validateRequest(request);
        BadRequestException.checkUnsupportedParam(request.getVolumeIds(), "volumeIds");
    }

    @Override
    protected Collection<TagActionResult> doProcess(final UpdateTagsRequest request) {
        final UpdateInstanceTagsParams params = new UpdateInstanceTagsParams(request.getCloud().name(),
                request.getTenantName(), request.getRegion(), request.getInstanceId(), request.getTags(), request.isOverwrite());
        return tagsManagementService.updateInstanceTags(params);
    }

    @Override
    protected Collection<SdkResourceTagDto> convertResult(final Collection<TagActionResult> result) {
        return result.stream()
                .map(Converter.Tag::convert)
                .toList();
    }
}
