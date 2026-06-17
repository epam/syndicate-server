package team.syndicate.chef.controller;

import io.maestro3.chef.model.ChefInstance;
import io.maestro3.chef.provider.ChefCertificatesBundleProvider;
import io.maestro3.chef.service.IChefInstanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import static team.syndicate.management.constant.ApiConstants.CHEF_CONTROLLER_SUFFIX;

/**
 * @author Serhii Akhmetshin
 * Created: 31/03/2026
 */

@RestController
@RequestMapping(CHEF_CONTROLLER_SUFFIX)
public class ChefController {
    private final ChefCertificatesBundleProvider bundleProvider;
    private final IChefInstanceService chefInstanceService;

    @Autowired
    public ChefController(ChefCertificatesBundleProvider bundleProvider, IChefInstanceService chefInstanceService) {
        this.bundleProvider = bundleProvider;
        this.chefInstanceService = chefInstanceService;
    }

    @GetMapping("/cert/{instanceId}")
    public byte[] getCertBundle(@PathVariable("instanceId") String instanceId) {
        ChefInstance instance = chefInstanceService.getInstance(instanceId);
        if (instance == null) {
            throw new IllegalArgumentException("Chef instance with id " + instanceId + " not found");
        }
        Map<String, String> params = new HashMap<>();
        params.put("instanceId", instanceId);
        if (instance.isConfigurationReceived()){
            chefInstanceService.setConfigurationReceived(instance);
            throw new IllegalStateException("Chef instance with id " + instanceId + " already has configuration received, " +
                    "certificate bundle cannot be provided");
        }
        byte[] provideFile = bundleProvider.provideFile(params);
        chefInstanceService.setConfigurationReceived(instance);
        return provideFile;
    }

    @PostMapping("/state")
    public void updateState() {
        // not implemented
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }
}
