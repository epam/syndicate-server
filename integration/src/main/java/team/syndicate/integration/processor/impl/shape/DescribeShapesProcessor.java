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

package team.syndicate.integration.processor.impl.shape;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.shape.SdkShapeInfo;
import io.maestro3.sdk.v3.request.shape.DescribeShapesRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.shape.IShapeManagementService;

import java.util.List;

@Component
public class DescribeShapesProcessor extends AbstractApiRequestProcessor<DescribeShapesRequest, List<SdkShapeInfo>> {

    private final IShapeManagementService shapeManagementService;

    @Autowired
    public DescribeShapesProcessor(IShapeManagementService shapeManagementService) {
        super(DescribeShapesRequest.class);
        this.shapeManagementService = shapeManagementService;
    }

    @Override
    public ActionType getActionType() {
        return ActionType.LIST_REGION_SHAPES;
    }

    @Override
    protected List<SdkShapeInfo> processRequest(DescribeShapesRequest request, RequestContext requestContext) {
        BadRequestException.checkUnsupportedParam(request.isNativeShapes(), "nativeShapes");
        return shapeManagementService.listShapes(request.getCloud().name(), request.getRegion(), request.getTenantName())
                .stream().toList();
    }
}
