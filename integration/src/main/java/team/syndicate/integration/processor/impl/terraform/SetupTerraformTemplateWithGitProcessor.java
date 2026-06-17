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
import io.maestro3.sdk.v3.request.terraform.SetupTerraformTemplateWithGitRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.terraform.engine.management.model.CreateOrUpdateTerraformTemplateParams;
import team.syndicate.terraform.engine.management.template.ITerraformTemplateStorageManagerProvider;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageType;

@Component
public class SetupTerraformTemplateWithGitProcessor
        extends AbstractSetupTerraformTemplateProcessor<SetupTerraformTemplateWithGitRequest> {

    @Autowired
    private SetupTerraformTemplateWithGitProcessor(ITenantService tenantService,
                                                   ITerraformTemplateService terraformTemplateService,
                                                   ITerraformTemplateStorageManagerProvider storageManagerProvider) {
        super(tenantService, SetupTerraformTemplateWithGitRequest.class,
                terraformTemplateService, storageManagerProvider);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.SETUP_TERRAFORM_TEMPLATE_WITH_GITHUB;
    }


    @Override
    protected TerraformTemplateStorageType getStorageType(SetupTerraformTemplateWithGitRequest request) {
        return TerraformTemplateStorageType.fromName(request.getProviderType())
                .filter(TerraformTemplateStorageType::isGitBased)
                .orElseThrow(() -> new BadRequestException("Got unknown git provider: " + request.getProviderType()));
    }

    @Override
    protected CreateOrUpdateTerraformTemplateParams buildTemplateParams(SetupTerraformTemplateWithGitRequest request) {
        return buildCommonParams(request)
                .withGitStorage()
                .withGitProvider(getStorageType(request))
                .withGitUrl(request.getGitUrl())
                .withGitToken(request.getGitPassword())
                .withGitBranch(request.getGitBranch())
                .withGitSubFolder(request.getGitTerraformDirectoryPath())
                .withGitWebHookAction(request.getWebHookAction())
                .build();
    }
}
