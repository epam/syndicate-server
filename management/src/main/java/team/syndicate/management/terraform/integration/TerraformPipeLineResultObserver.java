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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentInfo;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.entity.db.paas.PlatformServiceEntry;
import team.syndicate.management.paas.deployment.IPlatformServiceTerraformDeploymentManager;
import team.syndicate.management.service.IPlatformServiceEntryService;
import team.syndicate.management.terraform.integration.context.PaasTerraformPipeLineContextExtension;
import team.syndicate.terraform.engine.terraform.integration.IContextExtension;
import team.syndicate.terraform.engine.terraform.integration.TerraformPipeLineContext;
import team.syndicate.terraform.engine.terraform.integration.manager.ITerraformPipeLineResultObserver;

import java.util.Optional;

@Service
public class TerraformPipeLineResultObserver implements ITerraformPipeLineResultObserver {

    private static final Logger LOG = LoggerFactory.getLogger(TerraformPipeLineResultObserver.class);

    private final IPlatformServiceEntryService entryService;
    private final IPlatformServiceTerraformDeploymentManager serviceDeploymentManager;

    @Autowired
    public TerraformPipeLineResultObserver(IPlatformServiceEntryService entryService,
                                           IPlatformServiceTerraformDeploymentManager serviceDeploymentManager) {
        this.entryService = entryService;
        this.serviceDeploymentManager = serviceDeploymentManager;
    }

    @Override
    public void onPipeLineFinished(final TerraformPipeLineContext pipeLineContext, final PipeLineStatus status) {
        final IContextExtension contextExtension = pipeLineContext.getContextExtension();
        if (contextExtension instanceof PaasTerraformPipeLineContextExtension paasContextExtension) {
            processPaasPipeLineResult(paasContextExtension, status);
        }
    }

    private void processPaasPipeLineResult(final PaasTerraformPipeLineContextExtension paasContextExtension, final PipeLineStatus status) {
        final String serviceEntryId = paasContextExtension.serviceEntryId();
        Optional<PlatformServiceEntry> optionalServiceEntry = entryService.findById(serviceEntryId);
        if (optionalServiceEntry.isEmpty()) {
            LOG.warn("Got execution result for non-existed service entry {}", serviceEntryId);
            return;
        }

        final PlatformServiceEntry serviceEntry = optionalServiceEntry.get();
        final PlatformServiceDeploymentInfo deploymentInfo = serviceEntry.getDeploymentInfo();
        if (deploymentInfo.getProviderType() != PlatformServiceDeploymentType.TERRAFORM) {
            LOG.error("Got unexpected provider type {}", deploymentInfo.getProviderType());
            return;
        }

        serviceDeploymentManager.processTerraformPipeLineResult(serviceEntry, paasContextExtension, status);
    }
}
