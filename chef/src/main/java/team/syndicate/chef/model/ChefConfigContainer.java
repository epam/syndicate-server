package team.syndicate.chef.model;

import io.maestro3.chef.model.TenantChefConfiguration;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Objects;

@Document(collection = ChefConfigContainer.TABLE)
public final class ChefConfigContainer implements Serializable {
    public static final String TABLE = "TenantChefConfig";

    @Id
    private String id;
    @Field("tenant")
    private String tenant;
    @Field("region")
    private String region;
    @Field("chefConfiguration")
    private TenantChefConfiguration chefConfiguration;

    public ChefConfigContainer() {
    }

    public ChefConfigContainer(String tenant, String region, TenantChefConfiguration chefConfiguration) {
        this.tenant = Objects.requireNonNull(tenant, "tenant must not be null");
        this.region = Objects.requireNonNull(region, "region must not be null");
        this.chefConfiguration = Objects.requireNonNull(chefConfiguration, "chefConfiguration must not be null");
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTenant(String tenant) {
        this.tenant = tenant;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public void setChefConfiguration(TenantChefConfiguration chefConfiguration) {
        this.chefConfiguration = chefConfiguration;
    }

    public String getTenant() {
        return tenant;
    }

    public String getRegion() {
        return region;
    }

    public TenantChefConfiguration getChefConfiguration() {
        return chefConfiguration;
    }
}
