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

package team.syndicate.integration.processor.impl.paas;

import io.maestro3.sdk.v3.core.ActionType;
import io.maestro3.sdk.v3.model.paas.SdkTemplateVariableValidationDto;
import io.maestro3.sdk.v3.model.terraform.template.VariableType;
import io.maestro3.sdk.v3.request.paas.ValidatePlatformServiceVariablesRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.integration.component.context.RequestContext;
import team.syndicate.integration.processor.impl.AbstractApiRequestProcessor;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.StringUtils;

import java.util.Collections;
import java.util.List;

@Component
public class ValidatePlatformServiceParametersProcessor
        extends AbstractApiRequestProcessor<ValidatePlatformServiceVariablesRequest, List<SdkTemplateVariableValidationDto>> {

    @Autowired
    public ValidatePlatformServiceParametersProcessor() {
        super(ValidatePlatformServiceVariablesRequest.class);
    }

    @Override
    public ActionType getActionType() {
        return ActionType.VALIDATE_SERVICE_VARIABLES;
    }

    @Override
    protected List<SdkTemplateVariableValidationDto> processRequest(ValidatePlatformServiceVariablesRequest request, RequestContext requestContext) {
        final List<SdkTemplateVariableValidationDto> dtoList = request.getDtoList();
        if (CollectionUtils.isEmpty(dtoList)) {
            return Collections.emptyList();
        }

        for (SdkTemplateVariableValidationDto templateVariableValidationDto : dtoList) {
            final VariableType type = templateVariableValidationDto.getType();
            final String errorMessage = type.validateVariable(templateVariableValidationDto.getValue());
            if (StringUtils.isNotBlank(errorMessage)) {
                templateVariableValidationDto.setErrorMessage(errorMessage);
            }
        }
        return dtoList;
    }

}
