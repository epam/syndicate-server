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

package team.syndicate.integration.component.controller.reporting;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.syndicate.entity.reporting.SystemSharedResource;
import team.syndicate.entity.reporting.params.GetSystemSharedResourceParams;
import team.syndicate.integration.component.controller.ApiResponse;
import team.syndicate.integration.component.controller.reporting.response.SystemSharedResourceResponse;
import team.syndicate.integration.util.ApiUtils;
import team.syndicate.management.constant.ApiConstants;
import team.syndicate.management.reporting.IReportingManager;

import java.util.Collection;

@RestController
@RequestMapping(ApiConstants.REPORTING_SHARED_RESOURCES_PATH)
public class SystemSharedResourceController {

    private final IReportingManager reportingManager;

    @Autowired
    public SystemSharedResourceController(IReportingManager reportingManager) {
        this.reportingManager = reportingManager;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Collection<SystemSharedResourceResponse>>> listSystemResources() {
        final Collection<SystemSharedResourceResponse> systemResourceInfos = reportingManager.listSystemSharedResources()
                .stream()
                .map(SystemSharedResourceResponse::new)
                .toList();
        return ApiUtils.convert(new ApiResponse<>(systemResourceInfos, HttpStatus.OK.value(), null));
    }

    @GetMapping("/{resourceKey}")
    public ResponseEntity<ApiResponse<SystemSharedResourceResponse>> getSystemResource(
            @PathVariable("resourceKey") String resourceKey) {
        final GetSystemSharedResourceParams params = new GetSystemSharedResourceParams()
                .withId(resourceKey);
        final SystemSharedResource systemSharedResource = reportingManager.getSystemSharedResource(params);
        return ApiUtils.convert(new ApiResponse<>(new SystemSharedResourceResponse(systemSharedResource),
                HttpStatus.OK.value(), null));
    }

    @GetMapping("/{resourceKey}/download")
    public ResponseEntity<byte[]> downloadUserMailTemplate(@PathVariable("resourceKey") String resourceKey) {
        final GetSystemSharedResourceParams params = new GetSystemSharedResourceParams()
                .withId(resourceKey);
        final byte[] responseData = reportingManager.getSystemSharedResourceContent(params);

        final HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + resourceKey + ".ftl");
        headers.add(HttpHeaders.CONTENT_TYPE, "text/plain; charset=UTF-8");
        return ResponseEntity
                .ok()
                .headers(headers)
                .body(responseData);
    }
}
