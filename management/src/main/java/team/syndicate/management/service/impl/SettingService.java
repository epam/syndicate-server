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

package team.syndicate.management.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.ISettingDao;
import team.syndicate.entity.db.setting.Setting;
import team.syndicate.management.service.ISettingService;
import team.syndicate.utils.Asserts;
import team.syndicate.utils.JsonUtils;

import java.util.Optional;

@Service
public class SettingService implements ISettingService {

    private final ISettingDao settingDao;

    @Autowired
    public SettingService(ISettingDao settingDao) {
        this.settingDao = settingDao;
    }

    @Override
    public <T> Optional<Setting<T>> findByName(final String settingName) {
        Asserts.notBlank(settingName, "settingName");
        return settingDao.findByName(settingName);
    }

    @Override
    public <T> Optional<T> getValue(final String settingName) {
        Asserts.notBlank(settingName, "settingName");
        Optional<Setting<T>> setting = settingDao.findByName(settingName);
        return setting.map(Setting::getValue);
    }

    @Override
    public <T> Optional<T> getValue(final String settingName, TypeReference<T> reference) {
        Asserts.notBlank(settingName, "settingName");
        Optional<Setting<T>> setting = settingDao.findByName(settingName);
        return setting.map(s -> JsonUtils.convertValue(s.getValue(), reference));
    }

    @Override
    public <T> void saveSettings(final String settingName, T obj) {
        Asserts.notBlank(settingName, "settingName");
        settingDao.saveSetting(new Setting(settingName, obj));
    }
}
