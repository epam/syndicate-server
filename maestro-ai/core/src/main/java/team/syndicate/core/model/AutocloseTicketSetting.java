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

/**
 * @author Serhii Akhmetshin
 * Created: 08/08/2025
 */
public class AutocloseTicketSetting {
    private boolean enabled;
    private int hoursToWarning;
    private int hoursAfterWarning;

    public AutocloseTicketSetting() {
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getHoursToWarning() {
        return hoursToWarning;
    }

    public void setHoursToWarning(int hoursToWarning) {
        this.hoursToWarning = hoursToWarning;
    }

    public int getHoursAfterWarning() {
        return hoursAfterWarning;
    }

    public void setHoursAfterWarning(int hoursAfterWarning) {
        this.hoursAfterWarning = hoursAfterWarning;
    }
}
