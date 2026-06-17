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
import team.syndicate.entity.db.terraform.TerraformTemplate;
import team.syndicate.entity.db.terraform.TerraformTemplateDbUpdateParameters;
import team.syndicate.entity.terraform.TerraformTemplateInfoWrapper;
import team.syndicate.management.service.ITerraformTemplateService;
import team.syndicate.management.terraform.integration.context.PaasTerraformPipeLineContextExtension;
import team.syndicate.terraform.engine.management.interfaces.model.ITerraformEngineTemplateInfo;
import team.syndicate.terraform.engine.management.interfaces.service.ITerraformEngineTemplateInfoService;
import team.syndicate.terraform.engine.management.model.TerraformEngineTemplateUpdateContext;
import team.syndicate.terraform.engine.management.model.TerraformTemplateCreationData;
import team.syndicate.terraform.engine.terraform.integration.IContextExtension;
import team.syndicate.terraform.engine.terraform.integration.model.ITerraformTemplateInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateUpdateContext;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

@Service
public class TerraformTemplateInfoManager implements ITerraformEngineTemplateInfoService {

    private final ITerraformTemplateService templateService;

    @Autowired
    public TerraformTemplateInfoManager(ITerraformTemplateService templateService) {
        this.templateService = templateService;
    }

    @Override
    public Optional<ITerraformTemplateInfo> getTemplateInfo(String tenantName, String templateName, IContextExtension contextExtension) {
        Optional<TerraformTemplate> terraformTemplate = switch (contextExtension) {
            case PaasTerraformPipeLineContextExtension paasContextExtension ->
                    templateService.findSystemTemplateByName(templateName);
            case null, default -> templateService.find(tenantName, templateName);
        };
        return terraformTemplate.map(TerraformTemplateInfoWrapper::new);
    }

    @Override
    public void updateTemplate(final ITerraformTemplateInfo template,
                               final TerraformTemplateUpdateContext updateContext) {
        if (template == null) {
            return;
        }

        final TerraformTemplateDbUpdateParameters updateParameters = new TerraformTemplateDbUpdateParameters();
        addUpdateClause(updateContext, TerraformTemplateUpdateContext::getNewStatus,
                newTemplateStatus -> newTemplateStatus != template.getStatus(),
                updateParameters::withNewTemplateStatus);
        addUpdateClause(updateContext, TerraformTemplateUpdateContext::getNewProviders,
                newProviders -> !Objects.equals(newProviders, template.getProviders()),
                updateParameters::withNewProviders);
        addUpdateClause(updateContext, TerraformTemplateUpdateContext::getNewTemplateVariables,
                newTemplateVariables -> true,
                updateParameters::withNewTemplateVariables);
        addUpdateClause(updateContext, TerraformTemplateUpdateContext::getNewUserVariables,
                newUserVariables -> true,
                updateParameters::withNewUserVariables);
        updateParameters.withUpdateLastModificationTimestamp(updateContext.isUpdateLasModificationTimestamp());
        addUpdateClause(updateContext, TerraformTemplateUpdateContext::getNewStackId,
                newStackId -> true,
                updateParameters::withNewStackId);
        addUpdateClause(updateContext, TerraformTemplateUpdateContext::getNewStackCreationTimestamp,
                newStackCreationTimestamp -> true,
                updateParameters::withNewStackCreationTimestamp);
        addUpdateClause(updateContext, TerraformTemplateUpdateContext::getNewStackModificationTimestamp,
                newStackModificationTimestamp -> true,
                updateParameters::withNewStackModificationTimestamp);
        addUpdateClause(updateContext, TerraformTemplateUpdateContext::getNewErrorMessage,
                newErrorMessage -> true,
                updateParameters::withNewErrorMessage);

        if (updateContext instanceof TerraformEngineTemplateUpdateContext engineTemplateUpdateContext
                && template instanceof ITerraformEngineTemplateInfo engineTemplate) {
            addUpdateClause(engineTemplateUpdateContext, TerraformEngineTemplateUpdateContext::getNewTask,
                    newTask -> !engineTemplate.getTasksInProgress().containsKey(newTask.getTaskId()),
                    updateParameters::withNewTask);
            addUpdateClause(engineTemplateUpdateContext, TerraformEngineTemplateUpdateContext::getNewAutoTask,
                    newAutoTask -> engineTemplate.getAutoTaskQueue().contains(newAutoTask),
                    updateParameters::withNewAutoTask);
            addUpdateClause(engineTemplateUpdateContext, TerraformEngineTemplateUpdateContext::getNewStorageInfo,
                    newStorageInfo -> true,
                    updateParameters::withNewStorageInfo);
        }

        templateService.updateTemplate(template.getTemplateId(), updateParameters);
    }

    private <T, C extends TerraformTemplateUpdateContext> void addUpdateClause(final C updateContext,
                                                                               final Function<C, TerraformTemplateUpdateContext.UpdateParameter<T>> extractUpdateParamFunction,
                                                                               final Predicate<T> acceptanceCondition,
                                                                               final Consumer<T> consumer) {
        final TerraformTemplateUpdateContext.UpdateParameter<T> updateParameter = extractUpdateParamFunction.apply(updateContext);
        if (updateParameter == null) {
            return;
        }

        final T newValue = updateParameter.getValue();
        if (acceptanceCondition.test(newValue)) {
            consumer.accept(newValue);
        }
    }

    @Override
    public ITerraformEngineTemplateInfo create(final TerraformTemplateCreationData data) {
        final TerraformTemplate template = new TerraformTemplate()
                .withName(data.getTemplateName())
                .withDescription(data.getDescription())
                .withTenantName(data.getTenantName())
                .withTenantDisplayName(data.getTenantDisplayName())
                .withCloud(data.getCloud())
                .withStatus(data.getStatus())
                .withFormat(data.getFormat())
                .withOwner(data.getOwner())
                .withMultiStack(data.isMultiStack())
                .withSystem(data.isSystem())
                .withMetadata(data.getMetadata());
        templateService.save(template);
        return new TerraformTemplateInfoWrapper(template);
    }

    @Override
    public Optional<ITerraformEngineTemplateInfo> find(final String templateId) {
        return templateService.find(templateId)
                .map(TerraformTemplateInfoWrapper::new);
    }

    @Override
    public void removeTask(final String templateId, final String taskId) {
        templateService.removeTask(templateId, taskId);
    }

    @Override
    public Collection<ITerraformEngineTemplateInfo> findTemplatesWithQueuedTasks() {
        return templateService.findTemplatesWithQueuedTasks().stream()
                .map(TerraformTemplateInfoWrapper::new)
                .map(ITerraformEngineTemplateInfo.class::cast)
                .toList();
    }

    @Override
    public String pollQueuedTask(final ITerraformEngineTemplateInfo template) {
        templateService.pollQueuedTask(template.getTemplateId());
        return template.getAutoTaskQueue().poll();
    }

    @Override
    public void delete(final String templateId) {
        templateService.delete(templateId);
    }
}
