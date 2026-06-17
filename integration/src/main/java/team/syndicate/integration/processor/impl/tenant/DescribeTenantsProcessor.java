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

package team.syndicate.integration.processor.impl.tenant;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.resource.SdkTenantInfo;
import io.maestro3.sdk.v3.request.resource.DescribeTenantsRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DescribeTenantsProcessor extends AbstractApiRequestProcessor<DescribeTenantsRequest, List<SdkTenantInfo>> {

    @Autowired
    public DescribeTenantsProcessor(IRegionService regionService,
                                    ITenantService tenantService) {
        super(DescribeTenantsRequest.class);
        this.regionService = regionService;
        this.tenantService = tenantService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.DESCRIBE_TENANTS;
    }

    @Override
    protected List<SdkTenantInfo> processRequest(DescribeTenantsRequest request, RequestContext requestContext) {
        BadRequestException.checkUnsupportedParam(request.isHidden(), "hidden");
        final Collection<Tenant> tenants = tenantService.list(request.getCloud().name(),
                request.getTenantNames(), request.isInactive());
        if (CollectionUtils.isEmpty(tenants)) {
            return Collections.emptyList();
        }

        if (request.isInactive()) {
            return Converter.Tenant.convert(tenants).stream().toList();
        }
        final Set<String> regionNames = tenants.stream()
                .map(Tenant::getRegionNames)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
        final Map<String, Region> regionsMap = regionService.listByNames(regionNames).stream()
                .collect(Collectors.toMap(Region::getName, Function.identity()));
        return Converter.Tenant.convert(tenants, regionsMap).stream().toList();
    }
}
