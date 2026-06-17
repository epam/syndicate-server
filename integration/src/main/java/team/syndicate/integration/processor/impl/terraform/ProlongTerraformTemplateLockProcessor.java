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
import io.maestro3.sdk.v3.request.terraform.ProlongTerraformTemplateLockRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;

import java.util.Date;

@Component
public class ProlongTerraformTemplateLockProcessor extends AbstractTerraformTemplateStorageProcessor<ProlongTerraformTemplateLockRequest, Boolean> {

    @Autowired
    public ProlongTerraformTemplateLockProcessor(ITenantService tenantService,
                                                 ITerraformTemplateService templateService,
                                                 ITerraformTemplateStorageManagerProvider storageManagerProvider) {
        super(tenantService, ProlongTerraformTemplateLockRequest.class, templateService, storageManagerProvider);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.PROLONG_TERRAFORM_TEMPLATE_LOCK;
    }

    @Override
    protected Boolean processRequest(ProlongTerraformTemplateLockRequest request, RequestContext requestContext) {
        final Date expirationDate = new Date(request.getExpirationInMillis());
        BadRequestException.checkEqual(expirationDate.after(new Date()), true, "expiration date is invalid");
        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final String templateName = request.getTemplateName();

        final Tenant tenant = requestContext.getTenant(tenantDisplayName, cloud);
        final TerraformTemplate template = getTemplate(tenant.getName(), templateName);

        final TerraformTemplateStorageType storageType = template.getStorageInfo().getStorageType();
        final ITerraformTemplateStorageManager storageManager = getStorageManager(storageType);
        return storageManager.prolongTemplateLock(new TerraformTemplateInfoWrapper(template), request.getDescription(),
                expirationDate, requestContext.getRequester().email());
    }
}
