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

package team.syndicate.management.ssh_key.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.ssh_key.SshKey;
import team.syndicate.entity.db.ssh_key.SshKeySpread;
import team.syndicate.entity.db.ssh_key.SshKeySpreadStatus;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.ssh_key.SshKeyDto;
import team.syndicate.entity.ssh_key.UpdateSshKeySpreadEntity;
import team.syndicate.entity.ssh_key.params.AddSshKeyParams;
import team.syndicate.entity.ssh_key.params.DeleteSshKeyParams;
import team.syndicate.entity.ssh_key.params.DescribeSshKeysParams;
import team.syndicate.entity.ssh_key.params.UpdateSshKeySpreadingParams;
import team.syndicate.management.conversion.Converter;
import team.syndicate.management.exception.api.BadRequestException;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.exception.api.ServerException;
import team.syndicate.management.service.IRegionService;
import team.syndicate.management.service.ISshKeyService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.ssh_key.ISshKeyManagementService;
import team.syndicate.management.ssh_key.internal.ISshKeySpreadManagementService;
import team.syndicate.utils.CollectionUtils;
import team.syndicate.utils.SshUtils;
import team.syndicate.utils.StringUtils;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class SshKeyManagementService implements ISshKeyManagementService {

    private static final Logger LOG = LoggerFactory.getLogger(SshKeyManagementService.class);

    private static final Pattern SSH_KEY_NAME_PATTERN = Pattern.compile("[a-zA-Z0-9-_]{6,32}");
    private static final String INVALID_SSH_KEY_NAME_ERROR_MESSAGE = "SSH key name must be 6-32 characters long, and include only these characters: '0-9', 'a-z', 'A-Z', '-_'.";
    private static final Pattern SSH_PUBLIC_KEY_PATTERN = Pattern.compile("^ssh-rsa AAAAB3NzaC1yc[0-9A-Za-z+/\\n]{256,2048}={0,3}(.*)$");
    public static final String INVALID_SSH_PUBLIC_KEY_ERROR_MESSAGE = "Failed to parse the SSH public key. Please, check that your value is in the SSH RSA format.";

    private final IRegionService regionService;
    private final ITenantService tenantService;
    private final ISshKeyService sshKeyService;
    private final ISshKeySpreadManagementService spreadManagementService;

    @Autowired
    public SshKeyManagementService(IRegionService regionService,
                                   ITenantService tenantService,
                                   ISshKeyService sshKeyService,
                                   ISshKeySpreadManagementService spreadManagementService) {
        this.regionService = regionService;
        this.tenantService = tenantService;
        this.sshKeyService = sshKeyService;
        this.spreadManagementService = spreadManagementService;
    }

    @Override
    public SshKeyDto addKey(final AddSshKeyParams params) {
        final IKeySpreadingContext keySpreadingContext = getKeySpreadingContext(params);
        validateKeyName(params);

        final String publicPart = params.getPublicPart();
        final SshKeyDto sshKeyDto;
        if (StringUtils.isBlank(publicPart)) {
            sshKeyDto = buildNewKey(params, keySpreadingContext);
        } else {
            sshKeyDto = buildImportedKey(params, keySpreadingContext);
        }

        final List<SshKeySpread> spreads = keySpreadingContext.getKeySpreads(tenantService);
        final SshKey sshKey = Converter.SshKeyPair.convert(sshKeyDto, spreads);
        sshKeyService.save(sshKey);
        LOG.info("Saved SSH key {} info", params.getName());
        spreadManagementService.handleSshKeyCreationAsync(sshKey);
        return sshKeyDto;
    }

    @Override
    public void deleteKey(final DeleteSshKeyParams params) {
        final SshKey sshKey = sshKeyService.findByOwnerAndNameOrThrowException(params.owner(), params.name());
        spreadManagementService.handleSshKeyDeletionAsync(sshKey, sshKey.getSpreads());
        sshKeyService.delete(sshKey);
        LOG.info("SSH key {} info was cleared", sshKey.getName());
    }

    @Override
    public Collection<SshKeyDto> describeKeys(final DescribeSshKeysParams params) {
        return sshKeyService.list(params).stream()
                .map(Converter.SshKeyPair::convert)
                .flatMap(Collection::stream)
                .toList();
    }

    @Override
    public void updateKeySpreading(final UpdateSshKeySpreadingParams params) {
        final String keyName = params.keyName();
        // todo handle update entities for the same spread with contradictory actions
        final Collection<UpdateSshKeySpreadEntity> updateEntities = params.spreads();
        final boolean allRegions = params.allRegions();
        final String owner = params.owner();

        final SshKey sshKey = sshKeyService.findByOwnerAndNameOrThrowException(owner, keyName);
        final Map<CloudTenantDisplayNameKey, TenantRegionInfo> tenantInfoMap =
                validateSpecifiedResourcesExist(updateEntities, allRegions);
        final Map<String/*tenant name*/, Map<String/*region*/, SshKeySpread>> spreadsMap =
                mapExistingSpreadsOnTenantName(sshKey);

        final Map<UpdateSshKeySpreadEntity.UpdateSshKeySpreadingAction, List<UpdateSshKeySpreadEntity>> updateEntitiesByAction =
                updateEntities.stream().collect(Collectors.groupingBy(UpdateSshKeySpreadEntity::action));
        List<UpdateSshKeySpreadEntity> updateEntitiesForAdd = updateEntitiesByAction.get(UpdateSshKeySpreadEntity.UpdateSshKeySpreadingAction.ADD);
        removeSshKeySpreads(sshKey, updateEntitiesByAction.get(UpdateSshKeySpreadEntity.UpdateSshKeySpreadingAction.REMOVE),
                tenantInfoMap, spreadsMap, allRegions, CollectionUtils.isNotEmpty(updateEntitiesForAdd));
        addSshKeySpreads(sshKey, updateEntitiesForAdd, tenantInfoMap, spreadsMap, allRegions);
    }

    private Map<CloudTenantDisplayNameKey, TenantRegionInfo> validateSpecifiedResourcesExist(
            final Collection<UpdateSshKeySpreadEntity> updateEntities,
            final boolean allRegions) {
        Map<CloudTenantDisplayNameKey, TenantRegionInfo> tenantRegionInfoMap = new HashMap<>();
        for (UpdateSshKeySpreadEntity updateEntity : updateEntities) {
            final String cloud = updateEntity.cloud();
            final String tenantDisplayName = updateEntity.tenantDisplayName();

            final CloudTenantDisplayNameKey key = new CloudTenantDisplayNameKey(cloud, tenantDisplayName);
            final TenantRegionInfo tenantRegionInfo = tenantRegionInfoMap.computeIfAbsent(key, cloudTenantDisplayNameKey -> {
                final Tenant tenant = tenantService.findByDisplayNameOrThrowException(key.tenantDisplayName(), key.cloud());
                final Set<String> regionNames = tenant.getRegionNames();
                return new TenantRegionInfo(tenant.getName(), regionNames);
            });

            if (!allRegions && !tenantRegionInfo.regionNames().contains(updateEntity.regionName())) {
                throw new ResourceNotFoundException(String.format("Region %s not found for tenant %s",
                        updateEntity.regionName(), tenantDisplayName));
            }
        }
        return tenantRegionInfoMap;
    }

    private Map<String, List<UpdateSshKeySpreadEntity>> mapUpdateEntitiesOnTenantName(
            final Collection<UpdateSshKeySpreadEntity> updateEntities,
            final Map<CloudTenantDisplayNameKey, TenantRegionInfo> tenantInfoMap) {
        return updateEntities.stream()
                .collect(Collectors.groupingBy(entity -> {
                    CloudTenantDisplayNameKey key = new CloudTenantDisplayNameKey(entity.cloud(), entity.tenantDisplayName());
                    return tenantInfoMap.get(key).tenantName();
                }));
    }

    private Map<String, Map<String, SshKeySpread>> mapExistingSpreadsOnTenantName(final SshKey sshKey) {
        final Map<String, Map<String, SshKeySpread>> result = new HashMap<>();
        for (final SshKeySpread spread : sshKey.getSpreads()) {
            Map<String, SshKeySpread> spreadsOnRegion = result.computeIfAbsent(spread.getTenantName(), s -> new HashMap<>());
            spreadsOnRegion.put(spread.getRegionName(), spread);
        }
        return result;
    }

    private void removeSshKeySpreads(final SshKey sshKey,
                                     final Collection<UpdateSshKeySpreadEntity> updateEntities,
                                     final Map<CloudTenantDisplayNameKey, TenantRegionInfo> tenantInfoMap,
                                     final Map<String, Map<String, SshKeySpread>> spreadsMap,
                                     final boolean allRegions,
                                     final boolean addEntitiesExist) {
        if (CollectionUtils.isEmpty(updateEntities)) {
            return;
        }

        final Map<String, List<UpdateSshKeySpreadEntity>> updateEntitiesByTenantName = mapUpdateEntitiesOnTenantName(updateEntities, tenantInfoMap);
        final Collection<SshKeySpread> spreadsToDelete = new ArrayList<>();
        for (Map.Entry<String, List<UpdateSshKeySpreadEntity>> entry : updateEntitiesByTenantName.entrySet()) {
            final String tenantName = entry.getKey();
            for (UpdateSshKeySpreadEntity updateEntity : entry.getValue()) {
                final Collection<SshKeySpread> tenantSpreadsToDelete = removeSshKeySpread(updateEntity, spreadsMap.get(tenantName), allRegions);
                spreadsToDelete.addAll(tenantSpreadsToDelete);
            }
        }
        final List<SshKeySpread> actual = spreadsMap.values().stream()
                .map(Map::values)
                .flatMap(Collection::stream)
                .toList();
        if (actual.stream().map(SshKeySpread::getStatus).allMatch(SshKeySpreadStatus.FAILED::equals) && !addEntitiesExist) {
            throw new ServerException("Updating key is not allowed, at least one region should be provided for your SSH key");
        }
        sshKey.withSpreads(actual);
        sshKeyService.save(sshKey);
        spreadManagementService.handleSshKeyDeletionAsync(sshKey, spreadsToDelete);
    }

    private Collection<SshKeySpread> removeSshKeySpread(final UpdateSshKeySpreadEntity updateEntity,
                                                        final Map<String, SshKeySpread> spreadsOnRegionName,
                                                        final boolean allRegions) {
        if (CollectionUtils.isEmpty(spreadsOnRegionName)) {
            return Collections.emptySet();
        }

        Collection<SshKeySpread> spreadsToDelete;
        if (allRegions) {
            spreadsToDelete = spreadsOnRegionName.values();
            spreadsOnRegionName.clear();
        } else {
            final String regionName = updateEntity.regionName();
            final SshKeySpread sshKeySpread = spreadsOnRegionName.remove(regionName);
            spreadsToDelete = Optional.ofNullable(sshKeySpread)
                    .map(Collections::singleton)
                    .orElse(Collections.emptySet());
        }
        return spreadsToDelete;
    }

    private void addSshKeySpreads(final SshKey sshKey,
                                  final Collection<UpdateSshKeySpreadEntity> updateEntities,
                                  final Map<CloudTenantDisplayNameKey, TenantRegionInfo> tenantInfoMap,
                                  final Map<String, Map<String, SshKeySpread>> spreadsMap,
                                  final boolean allRegions) {
        if (CollectionUtils.isEmpty(updateEntities)) {
            return;
        }

        final Map<String, List<UpdateSshKeySpreadEntity>> updateEntitiesByTenantName = mapUpdateEntitiesOnTenantName(updateEntities, tenantInfoMap);
        final Map<String, Collection<String>> tenantRegionNames = tenantInfoMap.values().stream()
                .collect(Collectors.toMap(TenantRegionInfo::tenantName, TenantRegionInfo::regionNames));
        for (Map.Entry<String, List<UpdateSshKeySpreadEntity>> entry : updateEntitiesByTenantName.entrySet()) {
            final String tenantName = entry.getKey();
            for (UpdateSshKeySpreadEntity updateEntity : entry.getValue()) {
                Map<String, SshKeySpread> spreadsOnRegionName = spreadsMap.computeIfAbsent(tenantName, s -> new HashMap<>());
                addSshKeySpread(tenantName, updateEntity, spreadsOnRegionName, tenantRegionNames.get(tenantName), allRegions);
            }
        }

        final List<SshKeySpread> actual = spreadsMap.values().stream()
                .map(Map::values)
                .flatMap(Collection::stream)
                .toList();
        sshKey.withSpreads(actual);
        sshKeyService.save(sshKey);
        spreadManagementService.handleSshKeyCreationAsync(sshKey);
    }

    private void addSshKeySpread(final String tenantName,
                                 final UpdateSshKeySpreadEntity updateEntity,
                                 final Map<String, SshKeySpread> spreadsOnRegionName,
                                 final Collection<String> tenantRegionNames,
                                 final boolean allRegions) {
        final Collection<String> regionsToProcess;
        if (allRegions) {
            regionsToProcess = tenantRegionNames;
        } else {
            regionsToProcess = Collections.singleton(updateEntity.regionName());
        }

        for (final String regionName : regionsToProcess) {
            final SshKeySpread existingSpread = spreadsOnRegionName.get(regionName);
            if (existingSpread != null) {
                if (!SshKeySpreadStatus.FAILED.equals(existingSpread.getStatus())) {
                    continue;
                }
                existingSpread.withStatus(SshKeySpreadStatus.PENDING_CREATION)
                        .withStatusMessage(null);
            } else {
                final SshKeySpread newSpread = buildNewSpread(tenantName, regionName, updateEntity);
                spreadsOnRegionName.put(regionName, newSpread);
            }
        }
    }

    private SshKeySpread buildNewSpread(final String tenantName, final String regionName, final UpdateSshKeySpreadEntity updateEntity) {
        return new SshKeySpread()
                .withCloud(updateEntity.cloud())
                .withTenantName(tenantName)
                .withTenantDisplayName(updateEntity.tenantDisplayName())
                .withRegionName(regionName)
                .withStatus(SshKeySpreadStatus.PENDING_CREATION);
    }

    private IKeySpreadingContext getKeySpreadingContext(final AddSshKeyParams params) {
        if (params.isAllTenants()) {
            return new MultiRegionKeySpreadingContext(params, tenantService);
        }
        return new SingleRegionKeySpreadingContext(params, regionService, tenantService);
    }

    private void validateKeyName(final AddSshKeyParams params) {
        final String keyName = params.getName();
        final Matcher matcher = SSH_KEY_NAME_PATTERN.matcher(keyName);
        if (!matcher.matches()) {
            throw new BadRequestException(INVALID_SSH_KEY_NAME_ERROR_MESSAGE);
        }

        final boolean keyExist = sshKeyService.isKeyExist(keyName);
        if (keyExist) {
            throw new BadRequestException(String.format("Key pair with name %s already exists", keyName));
        }
    }

    private SshKeyDto buildNewKey(final AddSshKeyParams params, final IKeySpreadingContext keySpreadingContext) {
        final KeyPair keyPair;
        try {
            keyPair = SshUtils.generateSshKey();
            LOG.info("Generate new SSH key {}", params.getName());
            final String publicKey = SshUtils.getPublicPart((RSAPublicKey) keyPair.getPublic());
            final String privateKey = SshUtils.getPrivatePart((RSAPrivateKey) keyPair.getPrivate());

            return new SshKeyDto()
                    .withCloud(keySpreadingContext.getCloud())
                    .withTenant(keySpreadingContext.getTenantDisplayName())
                    .withRegion(keySpreadingContext.getRegionName())
                    .withName(params.getName())
                    .withStatus("ACTIVE")
                    .withPublicPart(publicKey)
                    .withPrivateKey(privateKey)
                    .withOwner(params.getRequester());
        } catch (Exception e) {
            throw new ServerException("Failed to generate new SSH keypair. Reason: " + e.getMessage());
        }
    }

    private SshKeyDto buildImportedKey(final AddSshKeyParams params, final IKeySpreadingContext keySpreadingContext) {
        validateProvidedPublicKey(params.getPublicPart(), params.getRequester());
        return new SshKeyDto()
                .withCloud(keySpreadingContext.getCloud())
                .withTenant(keySpreadingContext.getTenantDisplayName())
                .withRegion(keySpreadingContext.getRegionName())
                .withName(params.getName())
                .withStatus("ACTIVE")
                .withPublicPart(params.getPublicPart())
                .withOwner(params.getRequester());
    }

    private void validateProvidedPublicKey(final String publicKey, final String requester) {
        final Matcher matcher = SSH_PUBLIC_KEY_PATTERN.matcher(publicKey);
        if (!matcher.matches()) {
            throw new BadRequestException(INVALID_SSH_PUBLIC_KEY_ERROR_MESSAGE);
        }

        final Optional<SshKey> sshKey = sshKeyService.findByPublicPart(publicKey);
        if (sshKey.isEmpty()) {
            return;
        }

        final SshKey key = sshKey.get();
        if (requester.equals(key.getOwner())) {
            throw new ServerException(
                    String.format("This SSH key duplicates your other key. The name of the original key is %s", key.getName()));
        }
        throw new ServerException("This SSH key is already used by another user");
    }

    private interface IKeySpreadingContext {

        String getCloud();

        String getRegionName();

        String getTenantDisplayName();

        List<SshKeySpread> getKeySpreads(ITenantService tenantService);
    }

    private static class SingleRegionKeySpreadingContext implements IKeySpreadingContext {
        private final Region region;
        private final Tenant tenant;

        SingleRegionKeySpreadingContext(final AddSshKeyParams params, final IRegionService regionService, final ITenantService tenantService) {
            final String cloud = params.getCloud();
            final String regionName = params.getRegionName();
            final String tenantDisplayName = params.getTenantDisplayName();

            region = regionService.findByNameOrThrowException(regionName);
            tenant = tenantService.findByDisplayNameAndRegionIdOrThrowException(tenantDisplayName, cloud, region.getRegionId());
        }

        @Override
        public String getCloud() {
            return tenant.getCloud();
        }

        @Override
        public String getRegionName() {
            return region.getName();
        }

        @Override
        public String getTenantDisplayName() {
            return tenant.getDisplayName();
        }

        @Override
        public List<SshKeySpread> getKeySpreads(final ITenantService tenantService) {
            final SshKeySpread spread = new SshKeySpread()
                    .withCloud(tenant.getCloud())
                    .withTenantName(tenant.getName())
                    .withTenantDisplayName(tenant.getDisplayName())
                    .withRegionName(region.getName())
                    .withStatus(SshKeySpreadStatus.PENDING_CREATION);
            return Collections.singletonList(spread);
        }
    }

    private static class MultiRegionKeySpreadingContext implements IKeySpreadingContext {

        private static final int BATCH_SIZE = 15;

        private final long totalCount;
        private final String cloud;
        private final String tenantDisplayName;

        MultiRegionKeySpreadingContext(final AddSshKeyParams params, final ITenantService tenantService) {
            cloud = Optional.ofNullable(params.getCloud()).map(String::toUpperCase).orElse(null);
            tenantDisplayName = Optional.ofNullable(params.getTenantDisplayName()).map(String::toUpperCase).orElse(null);
            totalCount = tenantService.count(cloud, tenantDisplayName);
            if (totalCount == 0) {
                throw new ServerException("There are no available tenants");
            }
        }

        @Override
        public String getCloud() {
            return cloud;
        }

        @Override
        public String getRegionName() {
            return null;
        }

        @Override
        public String getTenantDisplayName() {
            return tenantDisplayName;
        }

        @Override
        public List<SshKeySpread> getKeySpreads(final ITenantService tenantService) {
            int skip = 0;
            final List<SshKeySpread> result = new CopyOnWriteArrayList<>();
            while (skip < totalCount) {
                final List<SshKeySpread> spreads = tenantService.list(cloud, tenantDisplayName, skip, BATCH_SIZE)
                        .stream()
                        .map(this::convert)
                        .flatMap(Collection::stream)
                        .toList();
                result.addAll(spreads);
                skip += BATCH_SIZE;
            }
            return result;
        }

        private List<SshKeySpread> convert(final Tenant tenant) {
            return tenant.getRegionNames().stream()
                    .map(regionName -> new SshKeySpread()
                            .withCloud(tenant.getCloud())
                            .withTenantName(tenant.getName())
                            .withTenantDisplayName(tenant.getDisplayName())
                            .withRegionName(regionName)
                            .withStatus(SshKeySpreadStatus.PENDING_CREATION))
                    .toList();
        }
    }

    private record CloudTenantDisplayNameKey(String cloud, String tenantDisplayName) {}

    private record TenantRegionInfo(String tenantName, Collection<String> regionNames) {}
}
