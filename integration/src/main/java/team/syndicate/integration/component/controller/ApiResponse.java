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

package team.syndicate.integration.component.controller;

import org.springframework.http.HttpStatus;

public class ApiResponse<T> {

    private T data;
    private int status;
    private String message;
    private long timestamp;

    public ApiResponse(T data, int status, String message) {
        this.data = data;
        this.status = status;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public static ApiResponse<Void> voidResponse(final int status, final String message) {
        return new ApiResponse<>(null, status, message);
    }

    public static ApiResponse<Void> notAuthorized(final String message) {
        return voidResponse(HttpStatus.UNAUTHORIZED.value(), message);
    }

    public T getData() {
        return data;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
