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

package team.syndicate.integration.processor.impl.region;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.resource.SdkRegionInfo;
import io.maestro3.sdk.v3.request.resource.DescribeRegionsRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.ITenantService;

import java.util.List;

@Component
public class DescribeRegionsProcessor extends AbstractApiRequestProcessor<DescribeRegionsRequest, List<SdkRegionInfo>> {

    @Autowired
    public DescribeRegionsProcessor(ITenantService tenantService) {
        super(DescribeRegionsRequest.class);
        this.tenantService = tenantService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_REGIONS;
    }

    @Override
    protected List<SdkRegionInfo> processRequest(DescribeRegionsRequest request, RequestContext requestContext) {
        BadRequestException.checkUnsupportedParam(request.isInactive(), "inactive");
        BadRequestException.checkUnsupportedParam(request.isIncludeHidden(), "includeHidden");
        final Tenant tenant = tenantService.findByDisplayNameOrThrowException(request.getTenantName(), request.getCloud().name());
        return Converter.Region.convert(tenant.getRegions()).stream().toList();
    }
}
