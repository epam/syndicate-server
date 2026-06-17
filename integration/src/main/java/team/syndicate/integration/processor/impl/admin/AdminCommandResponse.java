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

package team.syndicate.integration.processor.impl.admin;

import io.maestro3.sdk.v3.core.ResultStatus;

import java.net.HttpURLConnection;
import java.util.List;

public class AdminCommandResponse<T> {

    private final ResultStatus status;
    private final Integer code;
    private final String message;
    private final List<T> items;
    private final String tableTitle;
    private final List<String> warnings;

    public AdminCommandResponse(ResultStatus status, Integer code, String message) {
        this(status, code, message, null, null, null);
    }

    public AdminCommandResponse(ResultStatus status, Integer code, String message, List<T> items, String tableTitle, List<String> warnings) {
        this.status = status;
        this.code = code;
        this.message = message;
        this.items = items;
        this.tableTitle = tableTitle;
        this.warnings = warnings;
    }

    public static AdminCommandResponse<Void> success(String message) {
        return new AdminCommandResponse<>(ResultStatus.SUCCESS, HttpURLConnection.HTTP_OK, message);
    }

    public static AdminCommandResponse<Void> error(String message) {
        return error(HttpURLConnection.HTTP_BAD_REQUEST, message);
    }

    public static AdminCommandResponse<Void> error(int code, String message) {
        return new AdminCommandResponse<>(ResultStatus.FAILED, code, message);
    }

    public ResultStatus getStatus() {
        return status;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public List<T> getItems() {
        return items;
    }

    public String getTableTitle() {
        return tableTitle;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
