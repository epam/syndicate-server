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

package team.syndicate.management.service;

import com.fasterxml.jackson.core.type.TypeReference;
import team.syndicate.entity.db.setting.Setting;

import java.util.Optional;

public interface ISettingService {
    <T> Optional<Setting<T>> findByName(String settingName);

    <T> Optional<T> getValue(String settingName);

    <T> Optional<T> getValue(String settingName, TypeReference<T> reference);

    <T> void saveSettings(String settingName, T obj);
}
