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

package team.syndicate.reporting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author Serhii Akhmetshin
 * Created: 03/07/2025
 */
public class SesS3Notification {

    private Mail mail;
    private Receipt receipt;

    public Mail getMail() {
        return mail;
    }

    public Receipt getReceipt() {
        return receipt;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Mail {
        @JsonProperty("source")
        private String source;

        public String getSource() {
            return source;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Receipt {
        @JsonProperty("action")
        private Action action;

        public Action getAction() {
            return action;
        }

        public void setAction(Action action) {
            this.action = action;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Action {
            @JsonProperty("bucketName")
            private String bucketName;
            @JsonProperty("objectKey")
            private String objectKey;

            public String getBucketName() {
                return bucketName;
            }

            public String getObjectKey() {
                return objectKey;
            }
        }
    }

}
