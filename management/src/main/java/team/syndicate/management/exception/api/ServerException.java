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

package team.syndicate.management.exception.api;

import java.net.HttpURLConnection;

public class ServerException extends RuntimeException {

    private static final int DEFAULT_SERVER_ERROR_CODE = HttpURLConnection.HTTP_INTERNAL_ERROR;

    private final int errorCode;

    public ServerException(Throwable throwable) {
        this("Unexpected error occurred", throwable);
    }

    public ServerException(String message, Throwable throwable) {
        super(message, throwable);
        this.errorCode = DEFAULT_SERVER_ERROR_CODE;
    }

    public ServerException(String message) {
        this(message, DEFAULT_SERVER_ERROR_CODE);
    }

    protected ServerException(String message, int errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public int getErrorCode() {
        return errorCode;
    }
}
