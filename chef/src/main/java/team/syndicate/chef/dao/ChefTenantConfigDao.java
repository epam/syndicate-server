package team.syndicate.chef.dao;

import io.maestro3.chef.model.TenantChefConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import team.syndicate.chef.model.ChefConfigContainer;

@Service
public class ChefTenantConfigDao implements IChefTenantConfigDao {
    private final MongoTemplate mongoTemplate;

    @Autowired
    public ChefTenantConfigDao(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public TenantChefConfiguration find(String tenant, String region) {
        Query query = new Query(Criteria.where("tenant").is(tenant).and("region").is(region));
        ChefConfigContainer conf = mongoTemplate.findOne(query, ChefConfigContainer.class, ChefConfigContainer.TABLE);
        return conf == null ? null : conf.getChefConfiguration();
    }
}
