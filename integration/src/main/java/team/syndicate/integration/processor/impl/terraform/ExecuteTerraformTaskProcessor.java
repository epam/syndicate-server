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
import io.maestro3.sdk.v3.request.terraform.TerraformTaskRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.management.terraform.variable.ITerraformVariableGenerationHandler;
import team.syndicate.terraform.engine.management.interfaces.model.ITerraformEngineTemplateInfo;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;
import team.syndicate.terraform.engine.terraform.integration.task.TerraformTask;

import java.util.Map;

@Component
public class ExecuteTerraformTaskProcessor extends AbstractTerraformTemplateStorageProcessor<TerraformTaskRequest, Void> {

    private final ITerraformVariableGenerationHandler variableGenerationHandler;

    @Autowired
    public ExecuteTerraformTaskProcessor(ITenantService tenantService,
                                         ITerraformTemplateService templateService,
                                         ITerraformTemplateStorageManagerProvider storageManagerProvider,
                                         ITerraformVariableGenerationHandler variableGenerationHandler) {
        super(tenantService, TerraformTaskRequest.class, templateService, storageManagerProvider);
        this.variableGenerationHandler = variableGenerationHandler;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.EXECUTE_TERRAFORM_TASK;
    }

    @Override
    protected Void processRequest(TerraformTaskRequest request, RequestContext requestContext) {
        final String cloud = request.getCloud().name();
        final String tenantDisplayName = request.getTenantName();
        final String templateName = request.getTemplateName();
        final String requester = requestContext.getRequester().email();

        final Tenant tenant = requestContext.getTenant(tenantDisplayName, cloud);
        final String taskName = request.getTask().name();
        final TerraformTask task = TerraformTask.fromName(taskName)
                .orElseThrow(() -> new BadRequestException("Got unsupported terraform task: " + taskName));

        final TerraformTemplate template = getTemplate(tenant.getName(), templateName);
        final TerraformTemplateStorageType storageType = template.getStorageInfo().getStorageType();
        final ITerraformTemplateStorageManager storageManager = getStorageManager(storageType);
        final ITerraformEngineTemplateInfo templateInfo = new TerraformTemplateInfoWrapper(template);

        switch (task) {
            case PLAN -> {
                Map<String, TerraformUserVariable> variables = super.collectVariables(variableGenerationHandler,
                        request, template, requestContext);
                storageManager.planTemplate(templateInfo, requester, variables);
            }
            case DESTROY -> storageManager.destroyTemplateStack(templateInfo, request.getStackId(), requester);
            default -> throw new BadRequestException("Got unsupported task: " + task);
        }
        return null;
    }
}
