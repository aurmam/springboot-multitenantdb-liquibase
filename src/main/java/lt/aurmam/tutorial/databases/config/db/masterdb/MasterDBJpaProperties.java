package lt.aurmam.tutorial.databases.config.db.masterdb;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spring.masterdb.jpa")
public class MasterDBJpaProperties extends JpaProperties {
}

