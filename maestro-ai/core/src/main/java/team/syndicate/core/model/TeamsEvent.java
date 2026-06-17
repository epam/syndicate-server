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

package team.syndicate.core.model;

import com.microsoft.bot.schema.Activity;

/**
 * @author Serhii Akhmetshin
 * Created: 04/07/2024
 */
public class TeamsEvent extends IncomingEvent {
    private Activity activity;
    private String requesterAuth;

    public TeamsEvent(Activity activity, String id, String requesterAuth) {
        super(ChatType.BOT_MESSAGE, id);
        this.activity = activity;
        this.requesterAuth = requesterAuth;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public String getRequesterAuth() {
        return requesterAuth;
    }

    public void setRequesterAuth(String requesterAuth) {
        this.requesterAuth = requesterAuth;
    }
}
