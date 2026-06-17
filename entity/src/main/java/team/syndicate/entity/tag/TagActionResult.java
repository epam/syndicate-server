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

package team.syndicate.entity.tag;

public class TagActionResult {

    private final String tagKey;
    private final String tagValue;
    private final TagActionStatus actionStatus;
    private final String statusMessage;

    private TagActionResult(String tagKey, String tagValue, TagActionStatus actionStatus, String statusMessage) {
        this.tagKey = tagKey;
        this.tagValue = tagValue;
        this.actionStatus = actionStatus;
        this.statusMessage = statusMessage;
    }

    public static TagActionResult success(final String tagKey, final String tagValue) {
        return new TagActionResult(tagKey, tagValue, TagActionStatus.SUCCESS, null);
    }

    public static TagActionResult failure(final String tagKey, final String tagValue, final String message) {
        return new TagActionResult(tagKey, tagValue, TagActionStatus.FAILURE, message);
    }

    public String getTagKey() {
        return tagKey;
    }

    public String getTagValue() {
        return tagValue;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public boolean isSuccess() {
        return actionStatus == TagActionStatus.SUCCESS;
    }

    public enum TagActionStatus {
        SUCCESS, FAILURE
    }
}
