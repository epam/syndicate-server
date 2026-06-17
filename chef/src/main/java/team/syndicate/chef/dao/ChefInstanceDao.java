package team.syndicate.chef.dao;

import io.maestro3.chef.dao.IChefInstanceDao;
import io.maestro3.chef.model.AutoConfigurationState;
import io.maestro3.chef.model.ChefInstance;
import io.maestro3.chef.model.InstanceProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ChefInstanceDao implements IChefInstanceDao {
    private static final Logger LOG = LoggerFactory.getLogger(ChefInstanceDao.class);
    private static final String COLLECTION = "ChefInstances";
    private final MongoTemplate mongoTemplate;

    @Autowired
    public ChefInstanceDao(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public ChefInstance findByCertId(String certId) {
        if (certId == null || certId.isBlank()) {
            throw new IllegalArgumentException("certId can't be null or empty.");
        }
        return mongoTemplate.findOne(Query.query(Criteria.where("certId").is(certId)), ChefInstance.class, COLLECTION);
    }

    @Override
    public ChefInstance find(String instanceId) {
        if (instanceId == null || instanceId.isBlank()) {
            throw new IllegalArgumentException("instanceId can't be null or empty.");
        }
        return mongoTemplate.findOne(Query.query(Criteria.where("instanceId").is(instanceId)), ChefInstance.class, COLLECTION);
    }

    @Override
    public void setAdditionalData(ChefInstance instance, String data) {
        Assert.notNull(instance, "instance can't be null.");
        Update update = new Update().set("additionalData", data);
        Query query = Query.query(Criteria.where("instanceId").is(instance.getInstanceId()));
        mongoTemplate.updateFirst(query, update, COLLECTION);
        instance.setAdditionalData(data);
    }

    @Override
    public List<ChefInstance> findByTenantInRegionAndRole(String tenantName, String regionName, String role) {
        Query query = Query.query(Criteria.where("tenantName").is(tenantName)
                .and("regionName").is(regionName)
                .and("roles").is(role));
        return mongoTemplate.find(query, ChefInstance.class, COLLECTION);
    }

    @Override
    public List<ChefInstance> findAllInRegion(String tenantName, String regionId) {
        Query query = Query.query(Criteria.where("tenantName").is(tenantName)
                .and("regionId").is(regionId));
        return mongoTemplate.find(query, ChefInstance.class, COLLECTION);
    }

    @Override
    public ChefInstance findByResourceId(String resourceId) {
        return mongoTemplate.findOne(Query.query(Criteria.where("resourceId").is(resourceId)), ChefInstance.class, COLLECTION);
    }

    @Override
    public ChefInstance findByTenantInRegionAndInstanceId(String tenantName, String regionId, String instanceId) {
        Query query = Query.query(Criteria.where("tenantName").is(tenantName)
                .and("regionId").is(regionId)
                .and("resourceId").regex(instanceId));
        return mongoTemplate.findOne(query, ChefInstance.class, COLLECTION);
    }

    @Override
    public void removeByResourceId(String resourceId) {
        LOG.info("Removing Chef instance by resourceId={}", resourceId);
        mongoTemplate.remove(Query.query(Criteria.where("resourceId").is(resourceId)), ChefInstance.class, COLLECTION);
    }

    @Override
    public ChefInstance findByIp(String ip) {
        Assert.hasText(ip, "IP can't be null or empty.");
        Criteria criteria = new Criteria().orOperator(
                Criteria.where("privateIp").is(ip),
                Criteria.where("publicIp").is(ip)
        ).and("deleted").ne(true);
        return mongoTemplate.findOne(Query.query(criteria), ChefInstance.class, COLLECTION);
    }

    @Override
    public void setAutoConfigurationStateAndMeta(ChefInstance instance, AutoConfigurationState state) {
        Assert.notNull(instance, "instance can't be null.");
        Update update = new Update()
                .set("autoConfigurationState", state)
                .set("metaExist", instance.isMetaExist());
        Query query = Query.query(Criteria.where("instanceId").is(instance.getInstanceId()));
        mongoTemplate.findAndModify(query, update, ChefInstance.class, COLLECTION);
        instance.setAutoConfigurationState(state);
    }

    @Override
    public void updateInstanceNetworkSettings(String resourceId, String publicIp, String privateIp, String publicDns) {
        Update update = new Update()
                .set("publicIp", publicIp)
                .set("privateIp", privateIp)
                .set("fqdn", publicDns);
        mongoTemplate.findAndModify(Query.query(Criteria.where("resourceId").is(resourceId)), update, ChefInstance.class, COLLECTION);
    }

    @Override
    public void setChefServer(ChefInstance instance, String chefServer, String chefMode) {
        Assert.notNull(instance, "instance can't be null.");
        Update update = new Update()
                .set("chefServer", chefServer)
                .set("chefMode", chefMode);
        Query query = Query.query(Criteria.where("instanceId").is(instance.getInstanceId()));
        mongoTemplate.findAndModify(query, update, ChefInstance.class, COLLECTION);
        instance.setChefServer(chefServer);
        instance.setChefMode(chefMode);
    }

    @Override
    public void setRoles(ChefInstance instance, Set<String> roles) {
        Assert.notNull(instance, "instance can't be null.");
        Update update = new Update().set("roles", roles);
        Query query = Query.query(Criteria.where("instanceId").is(instance.getInstanceId()));
        mongoTemplate.findAndModify(query, update, ChefInstance.class, COLLECTION);
        instance.setRoles(roles);
    }

    @Override
    public void setConfigurationReceived(ChefInstance instance) {
        Assert.notNull(instance, "instance can't be null.");
        Update update = new Update()
                .set("configurationReceived", true)
                .inc("configurationReceiveAttempts", 1);
        Query query = Query.query(Criteria.where("instanceId").is(instance.getInstanceId()));
        mongoTemplate.findAndModify(query, update, ChefInstance.class, COLLECTION);
        instance.setConfigurationReceived(true);
        instance.setConfigurationReceiveAttempts(instance.getConfigurationReceiveAttempts() + 1);
    }

    @Override
    public void setSshKeySet(ChefInstance instance) {
        Assert.notNull(instance, "instance can't be null.");
        Update update = new Update().set("sshKeySet", true);
        Query query = Query.query(Criteria.where("instanceId").is(instance.getInstanceId()));
        mongoTemplate.findAndModify(query, update, ChefInstance.class, COLLECTION);
        instance.setSshKeySet(true);
    }

    @Override
    public String getInstancePublicKey(String instanceId) {
        Assert.hasText(instanceId, "instanceId can't be null or empty.");
        ChefInstance instance = mongoTemplate.findOne(Query.query(Criteria.where("instanceId").is(instanceId)), ChefInstance.class, COLLECTION);
        return instance != null ? instance.getPublicKey() : null;
    }

    @Override
    public void setProperties(ChefInstance instance, List<InstanceProperty> instanceProperties) {
        Assert.notNull(instance, "instance can't be null.");
        Update update = new Update().set("instanceProperties", instanceProperties);
        Query query = Query.query(Criteria.where("instanceId").is(instance.getInstanceId()));
        mongoTemplate.findAndModify(query, update, ChefInstance.class, COLLECTION);
        instance.setInstanceProperties(instanceProperties);
    }

    @Override
    public void setProperties(String instanceId, List<InstanceProperty> instanceProperties) {
        Update update = new Update().set("instanceProperties", instanceProperties);
        mongoTemplate.findAndModify(Query.query(Criteria.where("instanceId").is(instanceId)), update, ChefInstance.class, COLLECTION);
    }

    @Override
    public void saveInstance(ChefInstance chefInstance) {
        Assert.notNull(chefInstance, "chefInstance can't be null.");
        mongoTemplate.insert(chefInstance, COLLECTION);
        LOG.info("Chef instance saved: instanceId={}, resourceId={}", chefInstance.getInstanceId(), chefInstance.getResourceId());
    }

    @Override
    public void setScriptFiles(ChefInstance instance, Map<String, String> scriptFiles) {
        Assert.notNull(instance, "instance can't be null.");
        Update update = new Update().set("scriptFiles", scriptFiles);
        Query query = Query.query(Criteria.where("instanceId").is(instance.getInstanceId()));
        mongoTemplate.findAndModify(query, update, ChefInstance.class, COLLECTION);
        instance.setScriptFiles(scriptFiles);
    }
}
