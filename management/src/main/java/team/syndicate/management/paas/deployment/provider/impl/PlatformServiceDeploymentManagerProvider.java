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

package team.syndicate.management.paas.deployment.provider.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.paas.PlatformServiceDeploymentType;
import team.syndicate.management.paas.deployment.IPlatformServiceDeploymentManager;
import team.syndicate.management.paas.deployment.provider.IPlatformServiceDeploymentManagerProvider;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PlatformServiceDeploymentManagerProvider implements IPlatformServiceDeploymentManagerProvider {

    private final Map<PlatformServiceDeploymentType, IPlatformServiceDeploymentManager> deploymentManagers;

    @Autowired
    public PlatformServiceDeploymentManagerProvider(List<IPlatformServiceDeploymentManager> deploymentManagerList) {
        this.deploymentManagers = deploymentManagerList.stream()
                .collect(Collectors.toUnmodifiableMap(IPlatformServiceDeploymentManager::getDeploymentType, Function.identity()));
    }

    @Override
    public IPlatformServiceDeploymentManager provideDeploymentManager(final PlatformServiceDeploymentType deploymentType) {
        return Optional.ofNullable(deploymentManagers.get(deploymentType))
                .orElseThrow(() -> new IllegalArgumentException("There is no manager for deployment type " + deploymentType));
    }
}
