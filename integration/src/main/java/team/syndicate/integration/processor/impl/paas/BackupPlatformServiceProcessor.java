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

package team.syndicate.integration.processor.impl.paas;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.backup.BackupResponse;
import io.maestro3.sdk.v3.request.backup.BackupRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.paas.params.BackupPlatformServiceParams;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.paas.IPlatformServiceManager;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ITenantService;

import java.util.List;

@Component
public class BackupPlatformServiceProcessor extends AbstractApiRequestProcessor<BackupRequest, List<BackupResponse>> {

    private final IPlatformServiceManager platformServiceManager;

    @Autowired
    public BackupPlatformServiceProcessor(IRegionService regionService,
                                          ITenantService tenantService,
                                          IPlatformServiceManager platformServiceManager) {
        super(BackupRequest.class);
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.platformServiceManager = platformServiceManager;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.BACKUP_PLATFORM_SERVICE;
    }

    @Override
    protected List<BackupResponse> processRequest(final BackupRequest request, final RequestContext requestContext) {
        BadRequestException.checkUnsupportedParam(request.getInstances(), "instances");
        final String tenantDisplayName = request.getTenantName();
        final String regionName = request.getRegion();
        final String serviceEntryId = request.getServiceId();
        final String backupServer = request.getBackupServer();

        final Region region = requestContext.getRegion(regionName);
        final Tenant tenant = requestContext.getTenant(tenantDisplayName, region);
        final BackupPlatformServiceParams params = new BackupPlatformServiceParams(tenant, region, serviceEntryId, backupServer);
        return platformServiceManager.backupPlatformService(params);
    }
}
