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

package team.syndicate.entity.db.terraform;

import team.syndicate.terraform.engine.management.model.TerraformTemplateInProgressTask;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateStorageInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformTemplateVariable;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Map;
import java.util.Set;

public class TerraformTemplateDbUpdateParameters {

    private UpdateParameter<TemplateStatus> newTemplateStatus;
    private UpdateParameter<Set<String>> newProviders;
    private UpdateParameter<Map<String, TerraformTemplateVariable>> newTemplateVariables;
    private UpdateParameter<Map<String, TerraformUserVariable>> newUserVariables;
    private UpdateParameter<TerraformTemplateInProgressTask> newTask;
    private UpdateParameter<String> newAutoTask;
    private UpdateParameter<TerraformTemplateStorageInfo> newStorageInfo;
    private boolean updateLastModificationTimestamp;
    private UpdateParameter<String> newStackId;
    private UpdateParameter<Long> newStackCreationTimestamp;
    private UpdateParameter<Long> newStackModificationTimestamp;
    private UpdateParameter<Map<String, Object>> newMetadata;
    private UpdateParameter<String> newErrorMessage;

    public UpdateParameter<TemplateStatus> getNewTemplateStatus() {
        return newTemplateStatus;
    }

    public TerraformTemplateDbUpdateParameters withNewTemplateStatus(TemplateStatus newTemplateStatus) {
        this.newTemplateStatus = new UpdateParameter<>(newTemplateStatus);
        return this;
    }

    public UpdateParameter<Set<String>> getNewProviders() {
        return newProviders;
    }

    public TerraformTemplateDbUpdateParameters withNewProviders(Set<String> newProviders) {
        this.newProviders = new UpdateParameter<>(newProviders);
        return this;
    }

    public UpdateParameter<Map<String, TerraformTemplateVariable>> getNewTemplateVariables() {
        return newTemplateVariables;
    }

    public TerraformTemplateDbUpdateParameters withNewTemplateVariables(Map<String, TerraformTemplateVariable> newTemplateVariables) {
        this.newTemplateVariables = new UpdateParameter<>(newTemplateVariables);
        return this;
    }

    public UpdateParameter<Map<String, TerraformUserVariable>> getNewUserVariables() {
        return newUserVariables;
    }

    public TerraformTemplateDbUpdateParameters withNewUserVariables(Map<String, TerraformUserVariable> newUserVariables) {
        this.newUserVariables = new UpdateParameter<>(newUserVariables);
        return this;
    }

    public UpdateParameter<TerraformTemplateInProgressTask> getNewTask() {
        return newTask;
    }

    public TerraformTemplateDbUpdateParameters withNewTask(TerraformTemplateInProgressTask newTask) {
        this.newTask = new UpdateParameter<>(newTask);
        return this;
    }

    public UpdateParameter<String> getNewAutoTask() {
        return newAutoTask;
    }

    public TerraformTemplateDbUpdateParameters withNewAutoTask(String newAutoTask) {
        this.newAutoTask = new UpdateParameter<>(newAutoTask);
        return this;
    }

    public UpdateParameter<TerraformTemplateStorageInfo> getNewStorageInfo() {
        return newStorageInfo;
    }

    public TerraformTemplateDbUpdateParameters withNewStorageInfo(TerraformTemplateStorageInfo newStorageInfo) {
        this.newStorageInfo = new UpdateParameter<>(newStorageInfo);
        return this;
    }

    public boolean isUpdateLastModificationTimestamp() {
        return updateLastModificationTimestamp;
    }

    public TerraformTemplateDbUpdateParameters withUpdateLastModificationTimestamp(boolean updateLastModificationTimestamp) {
        this.updateLastModificationTimestamp = updateLastModificationTimestamp;
        return this;
    }

    public UpdateParameter<String> getNewStackId() {
        return newStackId;
    }

    public TerraformTemplateDbUpdateParameters withNewStackId(String newStackId) {
        this.newStackId = new UpdateParameter<>(newStackId);
        return this;
    }

    public UpdateParameter<Long> getNewStackCreationTimestamp() {
        return newStackCreationTimestamp;
    }

    public TerraformTemplateDbUpdateParameters withNewStackCreationTimestamp(Long newStackCreationTimestamp) {
        this.newStackCreationTimestamp = new UpdateParameter<>(newStackCreationTimestamp);
        return this;
    }

    public UpdateParameter<Long> getNewStackModificationTimestamp() {
        return newStackModificationTimestamp;
    }

    public TerraformTemplateDbUpdateParameters withNewStackModificationTimestamp(Long newStackModificationTimestamp) {
        this.newStackModificationTimestamp = new UpdateParameter<>(newStackModificationTimestamp);
        return this;
    }

    public UpdateParameter<Map<String, Object>> getNewMetadata() {
        return newMetadata;
    }

    public TerraformTemplateDbUpdateParameters withNewMetadata(Map<String, Object> newMetadata) {
        this.newMetadata = new UpdateParameter<>(newMetadata);
        return this;
    }

    public UpdateParameter<String> getNewErrorMessage() {
        return newErrorMessage;
    }

    public TerraformTemplateDbUpdateParameters withNewErrorMessage(String newErrorMessage) {
        this.newErrorMessage = new UpdateParameter<>(newErrorMessage);
        return this;
    }

    public record UpdateParameter<T>(T parameterValue) {}
}
