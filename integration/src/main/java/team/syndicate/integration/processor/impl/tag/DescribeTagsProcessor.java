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
import io.maestro3.sdk.v3.request.tag.DescribeTagRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.tag.params.DescribeInstanceTagsParams;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.tag.ITagsManagementService;

import java.util.Collection;
import java.util.Map;

@Component
public class DescribeTagsProcessor extends AbstractInstanceTagProcessor<DescribeTagRequest, Map<String, String>> {

    @Autowired
    public DescribeTagsProcessor(ITagsManagementService tagsManagementService) {
        super(DescribeTagRequest.class, tagsManagementService);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_TAGS;
    }

    @Override
    protected void validateRequest(final DescribeTagRequest request) {
        super.validateRequest(request);
        BadRequestException.checkUnsupportedParam(request.isSystemTagsIncluded(), "systemTagsIncluded");
    }

    @Override
    protected Map<String, String> doProcess(final DescribeTagRequest request) {
        final DescribeInstanceTagsParams params = new DescribeInstanceTagsParams(request.getCloud().name(),
                request.getTenantName(), request.getRegion(), request.getInstanceId());
        return tagsManagementService.describeInstanceTags(params);
    }

    @Override
    protected Collection<SdkResourceTagDto> convertResult(final Map<String, String> result) {
        return Converter.Tag.convert(result);
    }
}
