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

package team.syndicate.management.audit.cadf.converter;

import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.cadf.model.CadfTag;
import io.maestro3.sdk.v3.model.instance.SdkInstanceState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.cadf.CadfInstanceData;
import team.syndicate.entity.db.instance.Instance;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.utils.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CadfEventInstanceDataConverter extends AbstractCadfConverter implements ICadfConverter<CadfInstanceData> {

    private final IRegionService regionService;
    private final ITenantService tenantService;

    @Autowired
    public CadfEventInstanceDataConverter(IRegionService regionService, ITenantService tenantService) {
        this.regionService = regionService;
        this.tenantService = tenantService;
    }

    @Override
    public CadfAuditEvent convert(final CadfInstanceData cadfInstanceData) {
        throw new UnsupportedOperationException();
    }

    @Override
    public CadfInstanceData unconvert(final CadfAuditEvent cadfAuditEvent) {
        final String instanceId = extractRequiredAttachmentContent(cadfAuditEvent, "searchId");
        final String instanceName = extractRequiredAttachmentContent(cadfAuditEvent, "name");
        final String tenantDisplayName = extractRequiredAttachmentContent(cadfAuditEvent, "tenantName");
        final String regionName = extractRequiredAttachmentContent(cadfAuditEvent, "regionName");
        final String state = extractRequiredAttachmentContent(cadfAuditEvent, "instanceState");
        final Map<String, String> tags = getInstanceTags(cadfAuditEvent.getTags());

        Optional<Region> region = regionService.findByName(regionName);

        final String privateIp = extractAttachmentContent(cadfAuditEvent, "privateIp");
        final String publicIp = extractAttachmentContent(cadfAuditEvent, "publicIp");
        final String privateDnsName = extractAttachmentContent(cadfAuditEvent, "privateDnsName");
        final String publicDnsName = extractAttachmentContent(cadfAuditEvent, "publicDnsName");

        String cloud = null;
        String tenantName = null;
        if (region.isPresent()) {
            cloud = region.get().getCloud();
            Optional<Tenant> tenantOptional = tenantService.findByDisplayNameAndRegionId(tenantDisplayName, cloud, region.get().getRegionId());
            if (tenantOptional.isPresent()) {
                tenantName = tenantOptional.get().getName();
            }
        }

        final Instance instance = new Instance()
                .withInstanceId(instanceId)
                .withInstanceName(instanceName)
                .withTenantDisplayName(tenantDisplayName)
                .withRegionName(regionName)
                .withState(SdkInstanceState.fromValue(state).name())
                .withTags(tags)
                .withPrivateIp(privateIp)
                .withPublicIp(publicIp)
                .withCloud(cloud)
                .withTenantName(tenantName)
                .withPrivateDnsName(privateDnsName)
                .withPublicDnsName(publicDnsName);
        return new CadfInstanceData(instance);
    }

    private Map<String, String> getInstanceTags(final List<CadfTag> eventTags) {
        if (CollectionUtils.isEmpty(eventTags)) {
            return Collections.emptyMap();
        }
        return eventTags.stream()
                .collect(Collectors.toMap(CadfTag::getName, CadfTag::getValue));
    }
}
