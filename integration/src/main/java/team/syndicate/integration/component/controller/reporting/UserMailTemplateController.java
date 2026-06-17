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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.syndicate.entity.db.reporting.UserMailTemplate;
import team.syndicate.entity.reporting.UserMailTemplateDetails;
import team.syndicate.entity.reporting.params.CreateUserMailTemplateParams;
import team.syndicate.entity.reporting.params.DeleteUserMailTemplateParams;
import team.syndicate.entity.reporting.params.GetUserMailTemplateParams;
import team.syndicate.entity.reporting.params.ListUserMailTemplatesParams;
import team.syndicate.entity.reporting.params.UpdateUserMailTemplateParams;
import team.syndicate.integration.component.controller.ApiResponse;
import team.syndicate.integration.component.controller.reporting.request.CreateUserMailTemplateRequest;
import team.syndicate.integration.component.controller.reporting.request.UpdateUserMailTemplateRequest;
import team.syndicate.integration.component.controller.reporting.response.UserMailTemplateDetailedResponse;
import team.syndicate.integration.component.controller.reporting.response.UserMailTemplateResponse;
import team.syndicate.integration.util.ApiUtils;
import team.syndicate.management.constant.ApiConstants;
import team.syndicate.management.reporting.IReportingManager;

import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Collection;

@RestController
@RequestMapping(ApiConstants.REPORTING_USER_TEMPLATES_PATH)
public class UserMailTemplateController {

    private final IReportingManager reportingManager;

    @Autowired
    public UserMailTemplateController(IReportingManager reportingManager) {
        this.reportingManager = reportingManager;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserMailTemplateResponse>> createUserMailTemplate(@RequestBody final CreateUserMailTemplateRequest request) {
        final String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        final CreateUserMailTemplateParams params = new CreateUserMailTemplateParams()
                .withOwner(userId)
                .withNotificationId(request.getNotificationId())
                .withTemplateContent(request.getTemplateContent())
                .withDescription(request.getDescription());
        final UserMailTemplate userTemplate = reportingManager.createUserTemplate(params);
        final ApiResponse<UserMailTemplateResponse> response = new ApiResponse<>(new UserMailTemplateResponse(userTemplate),
                HttpURLConnection.HTTP_CREATED, "Mail template created");
        return ResponseEntity.created(
                        URI.create(ApiConstants.getResourceUri(ApiConstants.REPORTING_USER_TEMPLATES_PATH, userTemplate.getNotificationId())))
                .body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Collection<UserMailTemplateResponse>>> listUserMailTemplates() {
        final String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        final ListUserMailTemplatesParams params = new ListUserMailTemplatesParams().withOwner(userId);
        final Collection<UserMailTemplate> userMailTemplates = reportingManager.listUserTemplates(params);
        final Collection<UserMailTemplateResponse> responseData = userMailTemplates.stream()
                .map(UserMailTemplateResponse::new)
                .toList();
        return ApiUtils.convert(new ApiResponse<>(responseData, HttpStatus.OK.value(), null));
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<UserMailTemplateDetailedResponse>> getUserMailTemplate(@PathVariable("notificationId") String notificationId) {
        final String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        final GetUserMailTemplateParams params = new GetUserMailTemplateParams()
                .withOwner(userId)
                .withNotificationId(notificationId);
        final UserMailTemplateDetails templateDetails = reportingManager.getUserTemplate(params);
        final UserMailTemplateDetailedResponse responseData = new UserMailTemplateDetailedResponse(templateDetails);
        return ApiUtils.convert(new ApiResponse<>(responseData, HttpStatus.OK.value(), null));
    }

    @PutMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<UserMailTemplateResponse>> updateUserMailTemplate(
            @PathVariable("notificationId") String notificationId,
            @RequestBody final UpdateUserMailTemplateRequest request) {
        final String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        final UpdateUserMailTemplateParams params = new UpdateUserMailTemplateParams()
                .withOwner(userId)
                .withNotificationId(notificationId)
                .withTemplateContent(request.getTemplateContent())
                .withDescription(request.getDescription());
        final UserMailTemplate template = reportingManager.updateUserTemplate(params);
        return ApiUtils.convert(new ApiResponse<>(new UserMailTemplateResponse(template), HttpStatus.OK.value(), "Mail template updated"));
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> deleteUserMailTemplate(@PathVariable("notificationId") String notificationId) {
        final String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        final DeleteUserMailTemplateParams params = new DeleteUserMailTemplateParams()
                .withOwner(userId)
                .withNotificationId(notificationId);
        reportingManager.deleteUserTemplate(params);
        return ApiUtils.convert(ApiResponse.voidResponse(HttpStatus.OK.value(), "Mail template deleted"));
    }

    @GetMapping("/{notificationId}/download")
    public ResponseEntity<byte[]> downloadUserMailTemplate(@PathVariable("notificationId") String notificationId) {
        final String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        final GetUserMailTemplateParams params = new GetUserMailTemplateParams()
                .withOwner(userId)
                .withNotificationId(notificationId);
        final UserMailTemplateDetails templateDetails = reportingManager.getUserTemplate(params);
        final byte[] responseData = templateDetails.getContent().getBytes();

        final HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + notificationId + ".ftl");
        headers.add(HttpHeaders.CONTENT_TYPE, "text/plain; charset=UTF-8");
        return ResponseEntity
                .ok()
                .headers(headers)
                .body(responseData);
    }
}
