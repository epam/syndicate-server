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

package team.syndicate.management.terraform.integration.context;

import team.syndicate.management.paas.util.PaasUtils;
import team.syndicate.terraform.engine.terraform.integration.IRegionContextExtension;

public record PaasTerraformPipeLineContextExtension(String serviceName,
                                                    String serviceEntryId,
                                                    String taskId,
                                                    String regionName) implements IRegionContextExtension {

    private static final String PAAS_EXECUTION_DIRECTORY_PATH = "SYSTEM/PaaS/%s";

    @Override
    public String getName() {
        return "paas";
    }

    @Override
    public String getExecutionDirectoryPath() {
        return String.format(PAAS_EXECUTION_DIRECTORY_PATH, serviceName);
    }

    @Override
    public String getFileStorageDirectoryPath() {
        return PaasUtils.getFileStoragePaasDirectory(serviceName);
    }

    @Override
    public String getRegionName() {
        return regionName;
    }
}
