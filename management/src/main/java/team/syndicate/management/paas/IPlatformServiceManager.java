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

package team.syndicate.management.paas;

import io.maestro3.sdk.v3.model.backup.BackupResponse;
import team.syndicate.entity.paas.PlatformServiceDefinitionInfo;
import team.syndicate.entity.paas.PlatformServiceEntryInfo;
import team.syndicate.entity.paas.params.ActivatePlatformServiceParams;
import team.syndicate.entity.paas.params.BackupPlatformServiceParams;
import team.syndicate.entity.paas.params.DeactivatePlatformServiceParams;
import team.syndicate.entity.paas.params.ListPlatformServiceDefinitionsParams;
import team.syndicate.entity.paas.params.ListPlatformServiceEntriesParams;
import team.syndicate.entity.paas.params.RegisterPlatformServiceParams;
import team.syndicate.management.model.paas.PlatformServiceVariable;
import team.syndicate.management.schedule.paas.SchedulePlatformServiceEntry;

import java.util.Collection;
import java.util.List;

public interface IPlatformServiceManager {
    String registerPlatformService(RegisterPlatformServiceParams params);

    PlatformServiceEntryInfo activateService(ActivatePlatformServiceParams params);

    Collection<PlatformServiceVariable> getServiceVariables(String serviceName);

    Collection<PlatformServiceEntryInfo> listServiceEntries(ListPlatformServiceEntriesParams params);

    Collection<PlatformServiceDefinitionInfo> listServiceDefinitions(ListPlatformServiceDefinitionsParams params);

    void deactivateService(DeactivatePlatformServiceParams params);

    void deactivateService(SchedulePlatformServiceEntry serviceEntry, String requester);

    String unregisterPlatformService(String serviceName);

    List<BackupResponse> backupPlatformService(BackupPlatformServiceParams params);
}
