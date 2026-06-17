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

import com.fasterxml.jackson.core.type.TypeReference;
import io.maestro3.cadf.converter.ICadfConverter;
import io.maestro3.cadf.model.CadfAuditEvent;
import io.maestro3.cadf.model.CadfResource;
import io.maestro3.cadf.model.CadfResourceTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.agent.PrivateAgentInfo;
import team.syndicate.entity.db.agent.PrivateAgentRegionInfo;
import team.syndicate.management.service.ISdkKeyService;
import team.syndicate.utils.JsonUtils;

import java.util.List;
import java.util.Map;

@Component
public class CadfEventPrivateAgentInfoConverter extends AbstractCadfConverter implements ICadfConverter<PrivateAgentInfo> {

    public static final TypeReference<Map<String, List<PrivateAgentRegionInfo>>> CLOUD_REGION_INFO_TYPE = new TypeReference<>() {};

    private final ISdkKeyService sdkKeyService;

    @Autowired
    public CadfEventPrivateAgentInfoConverter(ISdkKeyService sdkKeyService) {
        this.sdkKeyService = sdkKeyService;
    }

    @Override
    public CadfAuditEvent convert(PrivateAgentInfo privateAgentInfo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PrivateAgentInfo unconvert(CadfAuditEvent cadfEvent) {
        if (!acceptEvent(cadfEvent)) {
            return null;
        }

        String agentName = extractAttachmentContent(cadfEvent, "agentName");
        String syncQueue = extractAttachmentContent(cadfEvent, "syncQueue");
        String asyncQueue = extractAttachmentContent(cadfEvent, "asyncQueue");
        String responseQueue = extractAttachmentContent(cadfEvent, "responseQueue");
        String exchange = extractAttachmentContent(cadfEvent, "exchange");
        String sdkKey = extractAttachmentContent(cadfEvent, "sdkKey");
        String agentInfo = extractAttachmentContent(cadfEvent, "agentInfo");
        Boolean force = extractAttachmentContent(cadfEvent, "force");

        validateKey(sdkKey);
        Map<String, List<PrivateAgentRegionInfo>> info = convertCloudRegionInfo(agentInfo);

        return new PrivateAgentInfo()
                .withAgentId(agentName)
                .withName(agentName)
                .withSyncQueue(syncQueue)
                .withAsyncQueue(asyncQueue)
                .withResponseQueue(responseQueue)
                .withExchangeName(exchange)
                .withSdkKey(sdkKey)
                .withInfo(info)
                .withForceUpdate(force);
    }

    private boolean acceptEvent(CadfAuditEvent cadfEvent) {
        String fullTypeUri = CadfResource.getFullTypeUri(cadfEvent.getTarget());
        String privateAgentRelativeUri = CadfResourceTypes.privateAgent().getRelativeUri();
        return fullTypeUri.endsWith(privateAgentRelativeUri);
    }

    private void validateKey(String sdkKey) {
        boolean keyExist = sdkKeyService.isKeyExist(sdkKey);
        if (!keyExist) {
            throw new IllegalStateException("Wrong SDK key provided. Access key: " + sdkKey);
        }
    }

    private Map<String, List<PrivateAgentRegionInfo>> convertCloudRegionInfo(String info) {
        return JsonUtils.parseJson(info, CLOUD_REGION_INFO_TYPE);
    }
}
