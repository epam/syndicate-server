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

import io.maestro3.sdk.v3.request.IRequest;
import io.maestro3.sdk.v3.request.terraform.BaseTerraformStackRequest;
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.management.terraform.variable.ITerraformVariableGenerationHandler;
import team.syndicate.management.terraform.variable.ServerVariableResolvingContext;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManager;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Map;

public abstract class AbstractTerraformTemplateStorageProcessor<REQ extends IRequest, RES>
        extends AbstractTerraformRequestProcessor<REQ, RES> {

    protected final ITerraformTemplateService templateService;
    private final ITerraformTemplateStorageManagerProvider storageManagerProvider;

    protected AbstractTerraformTemplateStorageProcessor(ITenantService tenantService, Class<REQ> requestClass,
                                                        ITerraformTemplateService templateService,
                                                        ITerraformTemplateStorageManagerProvider storageManagerProvider) {
        super(tenantService, requestClass);
        this.templateService = templateService;
        this.storageManagerProvider = storageManagerProvider;
    }

    protected TerraformTemplate getTemplate(final String tenantName, final String templateName) {
        return templateService.find(tenantName, templateName)
                .orElseThrow(() -> new ResourceNotFoundException("Terraform template", templateName));
    }

    protected ITerraformTemplateStorageManager getStorageManager(TerraformTemplateStorageType storageType) {
        return storageManagerProvider.provideStorageManager(storageType);
    }

    protected <R extends BaseTerraformStackRequest> Map<String, TerraformUserVariable> collectVariables(final ITerraformVariableGenerationHandler variableGenerationHandler,
                                                                                                        final R request,
                                                                                                        final TerraformTemplate template,
                                                                                                        final RequestContext requestContext) {
        final Map<String, TerraformUserVariable> requestVariables = Converter.Terraform.convertRequestVariables(request.getVariables());
        final ServerVariableResolvingContext variableResolvingContext = new ServerVariableResolvingContext(requestContext.getRequester().email());
        return variableGenerationHandler.fillServerVariables(template, requestVariables, variableResolvingContext);
    }
}
