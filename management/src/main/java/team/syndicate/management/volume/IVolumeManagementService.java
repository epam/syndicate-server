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

package team.syndicate.management.volume;

import io.maestro3.sdk.v3.model.instance.SdkVolume;
import io.maestro3.sdk.v3.request.volume.CreateAndAttachVolumeRequest;
import io.maestro3.sdk.v3.request.volume.DescribeVolumeRequest;
import io.maestro3.sdk.v3.request.volume.DetachVolumeRequest;
import io.maestro3.sdk.v3.request.volume.RemoveVolumeRequest;

import java.util.List;

public interface IVolumeManagementService {
    List<SdkVolume> createAndAttachVolume(CreateAndAttachVolumeRequest createAndAttachVolumeRequest);

    List<SdkVolume> describeVolumes(DescribeVolumeRequest describeVolumeRequest);

    void detachVolume(DetachVolumeRequest detachVolumeRequest);

    void deleteVolume(RemoveVolumeRequest removeVolumeRequest);
}
