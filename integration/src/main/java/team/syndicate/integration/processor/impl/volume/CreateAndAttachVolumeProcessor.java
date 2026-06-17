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

package team.syndicate.integration.processor.impl.volume;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.instance.SdkVolume;
import io.maestro3.sdk.v3.request.volume.CreateAndAttachVolumeRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.volume.IVolumeManagementService;

import java.util.List;

@Component
public class CreateAndAttachVolumeProcessor extends AbstractApiRequestProcessor<CreateAndAttachVolumeRequest, List<SdkVolume>> {

    private final IVolumeManagementService volumeManagementService;

    @Autowired
    public CreateAndAttachVolumeProcessor(IVolumeManagementService volumeManagementService) {
        super(CreateAndAttachVolumeRequest.class);
        this.volumeManagementService = volumeManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.CREATE_AND_ATTACH_VOLUME;
    }

    @Override
    protected List<SdkVolume> processRequest(CreateAndAttachVolumeRequest request, RequestContext requestContext) {
        return volumeManagementService.createAndAttachVolume(request);
    }
}
