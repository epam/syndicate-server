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

package team.syndicate.entity.terraform;

import team.syndicate.entity.db.terraform.TerraformStack;
import team.syndicate.terraform.engine.terraform.integration.model.ITerraformStackInfo;
import team.syndicate.terraform.engine.terraform.integration.model.TemplateStatus;
import team.syndicate.terraform.engine.terraform.integration.model.TerraformUserVariable;

import java.util.Map;
import java.util.Set;

public class TerraformStackInfoWrapper implements ITerraformStackInfo {

    private final TerraformStack stack;

    public TerraformStackInfoWrapper(TerraformStack stack) {
        this.stack = stack;
    }

    @Override
    public String getStackId() {
        return stack.getStackId();
    }

    @Override
    public TemplateStatus getStatus() {
        return stack.getStatus();
    }

    @Override
    public void setStatus(TemplateStatus status) {
        stack.withStatus(status);
    }

    @Override
    public Set<String> getProviders() {
        return stack.getProviders();
    }

    @Override
    public void setProviders(Set<String> providers) {
        stack.withProviders(providers);
    }

    @Override
    public Map<String, TerraformUserVariable> getVariables() {
        return stack.getVariables();
    }

    @Override
    public void setVariables(Map<String, TerraformUserVariable> variables) {
        stack.withVariables(variables);
    }

    @Override
    public String getSubDirectory() {
        return stack.getSubDirectory();
    }

    @Override
    public void setSubDirectory(String subDirectory) {
        stack.withSubDirectory(subDirectory);
    }

    @Override
    public long getCreationTimestamp() {
        return stack.getCreationTimestamp();
    }

    @Override
    public long getLastModificationTimestamp() {
        return stack.getLastModificationTimestamp();
    }

    @Override
    public void setLastModificationTimestamp(long lastModificationTimestamp) {
        stack.withLastModificationTimestamp(lastModificationTimestamp);
    }

    @Override
    public void setOutput(final Map<String, Object> output) {
        stack.withOutput(output);
    }

    @Override
    public Map<String, Object> getMetadata() {
        return stack.getMetadata();
    }

    @Override
    public void setMetadata(Map<String, Object> metadata) {
        stack.withMetadata(metadata);
    }

    @Override
    public String getErrorMessage() {
        return stack.getErrorMessage();
    }

    @Override
    public void setErrorMessage(String errorMessage) {
        stack.withErrorMessage(errorMessage);
    }
}
