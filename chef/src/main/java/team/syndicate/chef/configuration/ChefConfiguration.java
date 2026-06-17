package team.syndicate.chef.configuration;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("classpath:chef.properties")
@ComponentScan(basePackages = {
        "team.syndicate.chef",
        "io.maestro3.chef"
})
public class ChefConfiguration {
}
