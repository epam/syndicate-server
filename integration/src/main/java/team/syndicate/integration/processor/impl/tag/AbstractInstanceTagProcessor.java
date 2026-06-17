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

import io.maestro3.sdk.v3.model.instance.SdkResourceTagDto;
import io.maestro3.sdk.v3.request.tag.TagsActionRequest;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.tag.ITagsManagementService;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public abstract class AbstractInstanceTagProcessor<REQ extends TagsActionRequest, RES>
        extends AbstractApiRequestProcessor<REQ, List<SdkResourceTagDto>> {

    protected final ITagsManagementService tagsManagementService;

    protected AbstractInstanceTagProcessor(Class<REQ> requestClass, ITagsManagementService tagsManagementService) {
        super(requestClass);
        this.tagsManagementService = tagsManagementService;
    }

    @Override
    protected List<SdkResourceTagDto> processRequest(REQ request, RequestContext requestContext) {
        validateRequest(request);
        final RES result = doProcess(request);
        return convertResult(result).stream()
                .sorted(Comparator.comparing(dto -> dto.getTag().getKey()))
                .toList();
    }

    protected void validateRequest(final REQ request) {
        BadRequestException.checkUnsupportedParam(request.getRequestType(), "requestType");
        BadRequestException.checkUnsupportedParam(request.getAvailabilityZone(), "availabilityZone");
        BadRequestException.checkUnsupportedParam(request.getResourceGroup(), "resourceGroup");
    }

    protected abstract RES doProcess(final REQ request);

    protected abstract Collection<SdkResourceTagDto> convertResult(final RES result);
}
