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

package team.syndicate.management.exception;

public class UpdateException extends RuntimeException {

    private final Reason reason;

    public UpdateException(Reason reason) {
        super(reason.message);
        this.reason = reason;
    }

    public UpdateException(String message) {
        super(message);
        this.reason = null;
    }

    public Reason getReason() {
        return reason;
    }

    public enum Reason {
        NOTHING_TO_UPDATE("Nothing to update");

        private final String message;

        Reason(String message) {
            this.message = message;
        }
    }
}
