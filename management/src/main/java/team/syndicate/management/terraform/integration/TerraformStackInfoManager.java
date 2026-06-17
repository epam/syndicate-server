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

package team.syndicate.management.terraform.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.terraform.TerraformStack;
import team.syndicate.entity.terraform.TerraformStackInfoWrapper;
import team.syndicate.entity.terraform.TerraformTemplateDto;
import team.syndicate.management.service.ITerraformStackService;
import team.syndicate.management.terraform.integration.context.PaasTerraformPipeLineContextExtension;
import team.syndicate.terraform.engine.management.interfaces.service.ITerraformEngineStackInfoService;
import team.syndicate.terraform.engine.terraform.integration.IContextExtension;
import team.syndicate.terraform.engine.terraform.integration.model.ITerraformStackInfo;
import team.syndicate.terraform.engine.terraform.integration.model.ITerraformTemplateInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class TerraformStackInfoManager implements ITerraformEngineStackInfoService {

    private final ITerraformStackService stackService;

    @Autowired
    public TerraformStackInfoManager(ITerraformStackService stackService) {
        this.stackService = stackService;
    }

    @Override
    public ITerraformStackInfo createStack(final ITerraformTemplateInfo terraformTemplate,
                                           final String tenantName,
                                           final IContextExtension contextExtension) {
        final TerraformTemplateDto.Builder terraformTemplateDtoBuilder = TerraformTemplateDto.builder()
                .withCloud(terraformTemplate.getCloud())
                .withTenantName(tenantName)
                .withTemplateId(terraformTemplate.getTemplateId())
                .withName(terraformTemplate.getName())
                .withTemplateStatus(TemplateStatus.PENDING_PLANNING)
                .withDescription(terraformTemplate.getDescription())
                .withOwner(terraformTemplate.getOwner())
                .withProviders(terraformTemplate.getProviders())
                .withStorageInfo(terraformTemplate.getStorageInfo());
        populateWithExtendedInfo(terraformTemplateDtoBuilder, contextExtension);
        final TerraformStack stack = stackService.createStack(terraformTemplateDtoBuilder.build());
        return new TerraformStackInfoWrapper(stack);
    }

    private void populateWithExtendedInfo(final TerraformTemplateDto.Builder dtoBuilder, final IContextExtension contextExtension) {
        if (contextExtension instanceof PaasTerraformPipeLineContextExtension paasContextExtension) {
            dtoBuilder.withServiceEntryId(paasContextExtension.serviceEntryId());
        }
    }

    @Override
    public Optional<ITerraformStackInfo> getSingleStack(final ITerraformTemplateInfo terraformTemplateInfo) {
        if (terraformTemplateInfo == null) {
            return Optional.empty();
        }

        return stackService.getSingleStack(terraformTemplateInfo.getTemplateId())
                .map(TerraformStackInfoWrapper::new);
    }

    @Override
    public Optional<ITerraformStackInfo> getStack(final String stackId) {
        return stackService.getStack(stackId)
                .map(TerraformStackInfoWrapper::new);
    }

    @Override
    public void updateStackStatus(final ITerraformStackInfo stackInfo, final TemplateStatus newStatus) {
        updateStackStatus(stackInfo, newStatus, null, false);
    }

    @Override
    public void updateStackStatus(final ITerraformStackInfo stackInfo,
                                  final TemplateStatus newStatus,
                                  final String errorMessage,
                                  final boolean updateModificationTimestamp) {
        if (stackInfo == null) {
            return;
        }

        if (!updateModificationTimestamp && Objects.equals(newStatus, stackInfo.getStatus())
                && Objects.equals(errorMessage, stackInfo.getErrorMessage())) {
            return;
        }

        if (updateModificationTimestamp) {
            final long modificationTimestamp = System.currentTimeMillis();
            stackService.updateStackStatus(stackInfo.getStackId(), newStatus, errorMessage, modificationTimestamp);
            stackInfo.setLastModificationTimestamp(modificationTimestamp);
        } else {
            stackService.updateStackStatus(stackInfo.getStackId(), newStatus, errorMessage, -1L);
        }
        stackInfo.setStatus(newStatus);
        stackInfo.setErrorMessage(errorMessage);
    }

    @Override
    public void updateStackVariables(final ITerraformStackInfo stackInfo, final Map<String, TerraformUserVariable> newVariables) {
        if (stackInfo == null) {
            return;
        }
        if (Objects.equals(newVariables, stackInfo.getVariables())) {
            return;
        }

        stackService.updateStackVariables(stackInfo.getStackId(), newVariables);
        stackInfo.setVariables(newVariables);
    }

    @Override
    public void deleteStack(final ITerraformStackInfo stackInfo) {
        if (stackInfo == null) {
            return;
        }
        stackService.delete(stackInfo.getStackId());
    }

    @Override
    public void actualizeStackInfo(final ITerraformStackInfo stackInfo,
                                   final ITerraformTemplateInfo templateInfo,
                                   final IContextExtension contextExtension) {
        actualizeProviders(stackInfo, templateInfo);
        actualizeSubDirectory(stackInfo, templateInfo);
    }

    private void actualizeProviders(final ITerraformStackInfo stackInfo, final ITerraformTemplateInfo templateInfo) {
        final Set<String> templateProviders = templateInfo.getProviders();
        final Set<String> stackProviders = stackInfo.getProviders();
        if (!Objects.equals(templateProviders, stackProviders)) {
            stackService.updateStackProviders(stackInfo.getStackId(), templateProviders);
            stackInfo.setProviders(templateProviders);
        }
    }

    private void actualizeSubDirectory(final ITerraformStackInfo stackInfo, final ITerraformTemplateInfo templateInfo) {
        final TerraformTemplateStorageInfo templateStorageInfo = templateInfo.getStorageInfo();
        if (!templateStorageInfo.getStorageType().isGitBased()) {
            return;
        }

        final Map<String, String> templateStorageParams = templateStorageInfo.getStorageParams();
        final String templateSubDirectory = templateStorageParams.get(TerraformTemplateStorageInfo.Fields.GIT_SUB_DIRECTORY);
        if (!Objects.equals(templateSubDirectory, stackInfo.getSubDirectory())) {
            stackService.updateStackSubDirectory(stackInfo.getStackId(), templateSubDirectory);
            stackInfo.setSubDirectory(templateSubDirectory);
        }
    }

    @Override
    public void updateStackOutput(final ITerraformStackInfo stackInfo, final Map<String, Object> output) {
        if (stackInfo == null) {
            return;
        }

        stackService.updateStackOutput(stackInfo.getStackId(), output);
        stackInfo.setOutput(output);
    }

    @Override
    public Collection<ITerraformStackInfo> findByTemplateName(final String tenantName, final String templateName) {
        return stackService.findByTemplateName(tenantName, templateName)
                .stream()
                .map(TerraformStackInfoWrapper::new)
                .map(ITerraformStackInfo.class::cast)
                .toList();
    }

    @Override
    public Optional<ITerraformStackInfo> findByTemplateName(final String tenantName, final String templateName, final String stackId) {
        return stackService.findByTemplateName(tenantName, templateName, stackId)
                .map(TerraformStackInfoWrapper::new);
    }

    @Override
    public Collection<ITerraformStackInfo> findByTemplateId(final String templateId) {
        return stackService.findByTemplateId(templateId)
                .stream()
                .map(TerraformStackInfoWrapper::new)
                .map(ITerraformStackInfo.class::cast)
                .toList();
    }
}
