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

package team.syndicate.integration.processor.impl.terraform;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.locks.SdkLock;
import io.maestro3.sdk.v3.request.terraform.GetTerraformTemplateLockRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.terraform.engine.management.model.TerraformTemplateLockInfo;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;

import java.util.Optional;

@Component
public class GetTerraformTemplateLockProcessor extends AbstractTerraformTemplateStorageProcessor<GetTerraformTemplateLockRequest, SdkLock> {

    @Autowired
    public GetTerraformTemplateLockProcessor(ITenantService tenantService,
                                             ITerraformTemplateService templateService,
                                             ITerraformTemplateStorageManagerProvider storageManagerProvider) {
        super(tenantService, GetTerraformTemplateLockRequest.class, templateService, storageManagerProvider);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.GET_TERRAFORM_TEMPLATE_LOCK;
    }

    @Override
    protected SdkLock processRequest(GetTerraformTemplateLockRequest request, RequestContext requestContext) {
        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final String templateName = request.getTemplateName();

        final Tenant tenant = requestContext.getTenant(tenantDisplayName, cloud);
        final TerraformTemplate template = getTemplate(tenant.getName(), templateName);

        final TerraformTemplateStorageType storageType = template.getStorageInfo().getStorageType();
        final ITerraformTemplateStorageManager storageManager = getStorageManager(storageType);
        final TerraformTemplateLockInfo templateLock = storageManager.getTemplateLock(new TerraformTemplateInfoWrapper(template));
        return Optional.ofNullable(templateLock)
                .map(Converter.Lock::convert)
                .orElseThrow(() -> new ServerException(String.format("Template %s is not locked", templateName)));
    }
}
