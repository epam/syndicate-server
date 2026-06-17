package team.syndicate.chef.dao;

import io.maestro3.chef.dao.IChefConfigurationDao;
import io.maestro3.chef.model.ChefConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChefConfigurationDao implements IChefConfigurationDao {
    private final MongoTemplate mongoTemplate;

    @Autowired
    public ChefConfigurationDao(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public ChefConfiguration findByRegionName(String region) {
        if (region == null || region.isBlank()) {
            throw new IllegalArgumentException("region can't be null or empty.");
        }
        Query query = new Query(Criteria.where("zones").in(region));
        return mongoTemplate.findOne(query, ChefConfiguration.class, ChefConfiguration.TABLE_NAME);
    }

    @Override
    public ChefConfiguration find(String serverId) {
        if (serverId == null || serverId.isBlank()) {
            throw new IllegalArgumentException("serverId can't be null or empty.");
        }
        Query query = new Query(Criteria.where(ChefConfiguration.FIELD_SERVER_ID).is(serverId.toLowerCase()));
        return mongoTemplate.findOne(query, ChefConfiguration.class, ChefConfiguration.TABLE_NAME);
    }

    @Override
    public void save(ChefConfiguration chefConfiguration) {
        if (chefConfiguration == null) {
            throw new IllegalArgumentException("chefConfiguration can't be null.");
        }
        mongoTemplate.save(chefConfiguration, ChefConfiguration.TABLE_NAME);
    }

    @Override
    public void update(ChefConfiguration chefConfiguration) {
        if (chefConfiguration == null) {
            throw new IllegalArgumentException("chefConfiguration can't be null.");
        }
        mongoTemplate.save(chefConfiguration, ChefConfiguration.TABLE_NAME);
    }

    @Override
    public ChefConfiguration findByTenantInRegionId(String tenantInRegionId) {
        if (tenantInRegionId == null || tenantInRegionId.isBlank()) {
            throw new IllegalArgumentException("tenantInRegionId can't be null or empty.");
        }
        Query query = new Query(Criteria.where(ChefConfiguration.FIELD_TENANT_IN_REGION_ID).is(tenantInRegionId));
        return mongoTemplate.findOne(query, ChefConfiguration.class, ChefConfiguration.TABLE_NAME);
    }

    public List<ChefConfiguration> findAll() {
        return mongoTemplate.findAll(ChefConfiguration.class, ChefConfiguration.TABLE_NAME);
    }
}
