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
import io.maestro3.sdk.v3.request.tag.DeleteTagsRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.tag.TagActionResult;
import team.syndicate.entity.tag.params.DeleteInstanceTagsParams;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.tag.ITagsManagementService;

import java.util.Collection;

@Component
public class DeleteTagsProcessor extends AbstractInstanceTagProcessor<DeleteTagsRequest, Collection<TagActionResult>> {

    @Autowired
    public DeleteTagsProcessor(ITagsManagementService tagsManagementService) {
        super(DeleteTagsRequest.class, tagsManagementService);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DELETE_TAGS;
    }

    @Override
    protected Collection<TagActionResult> doProcess(final DeleteTagsRequest request) {
        final DeleteInstanceTagsParams params = new DeleteInstanceTagsParams(request.getCloud().name(),
                request.getTenantName(), request.getRegion(), request.getInstanceId(), request.getTags());
        return tagsManagementService.deleteInstanceTags(params);
    }

    @Override
    protected Collection<SdkResourceTagDto> convertResult(final Collection<TagActionResult> result) {
        return result.stream()
                .map(Converter.Tag::convert)
                .toList();
    }
}
