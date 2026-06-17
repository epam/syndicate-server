package team.syndicate.chef.service;

import io.maestro3.chef.service.IChefInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.ISettingDao;
import team.syndicate.entity.db.setting.Setting;

import java.util.Optional;

@Service
public class ChefInfoService implements IChefInfoService {
    private final ISettingDao settingDao;

    private static final String AUTOCONFIGURATION_CHEF_ENABLED = "AUTOCONFIGURATION_CHEF_ENABLED";
    private static final String CORE_API_HOST = "CORE_API_HOST";
    private static final String MANAGEMENT_INIT_SCRIPT_STORAGE_URL = "MANAGEMENT_INIT_SCRIPT_STORAGE_URL";

    @Autowired
    public ChefInfoService(ISettingDao settingDao) {
        this.settingDao = settingDao;
    }

    @Override
    public String getAutoconfigurationBucketName() {
        return getString(IChefInfoService.AUTOCONFIGURATION_BUCKET_NAME);
    }

    @Override
    public String getCurrentChefVersion() {
        return getString(IChefInfoService.CURRENT_CHEF_VERSION);
    }

    @Override
    public String getChefEnv() {
        return getString(IChefInfoService.CHEF_ENV);
    }

    @Override
    public String getPrefix() {
        return getString(IChefInfoService.CHEF_PREFIX);
    }

    @Override
    public String getConfigurationUrl() {
        return getString(IChefInfoService.CHEF_STORAGE_CONFIG);
    }

    @Override
    public String getChefNodeName() {
        return getString(IChefInfoService.CHEF_NODE_NAME);
    }

    @Override
    public String getChefStateUrl() {
        return getString(IChefInfoService.AUTOCONFIGURATION_STATE_URL);
    }

    @Override
    public String getCertUrl() {
        return getString(IChefInfoService.AUTOCONFIGURATION_CERT_URL);
    }

    @Override
    public String getInitScriptStorageUrl() {
        return getString(MANAGEMENT_INIT_SCRIPT_STORAGE_URL);
    }

    @Override
    public String getApiHost() {
        return getString(CORE_API_HOST);
    }

    @Override
    public boolean isChefEnabled() {
        return getBoolean(AUTOCONFIGURATION_CHEF_ENABLED);
    }

    @Override
    public boolean isUserScriptsEnabled(String cloud) {
        return false;
    }

    private String getString(String key) {
        Optional<Setting<String>> setting = settingDao.findByName(key);
        return setting.map(Setting::getValue).orElse("");
    }

    private boolean getBoolean(String key) {
        Optional<Setting<Boolean>> setting = settingDao.findByName(key);
        return setting.map(Setting::getValue).orElse(false);
    }
}
