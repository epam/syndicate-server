package team.syndicate.chef.service;

import io.maestro3.chef.service.IFileAccessService;
import org.springframework.stereotype.Service;

/**
 * @author Serhii Akhmetshin
 * Created: 31/03/2026
 */
@Service
public class ChefFileAccessService implements IFileAccessService {
    @Override
    public String prepareUserScriptToken(String userScriptId, String userScriptName) {
        return null;
    }
}
